import os
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parent


def run(inputs):
    mode = inputs.get("mode")
    if mode not in ("partials","bulk","retry"):
        raise ValueError("Choose a return sequence.")
    request = ["R1 KIT 1","R2 KIT 1","R3 KIT 1"] if mode!="bulk" else ["R1 KIT 3"]
    if mode=="retry":
        request += ["R1 KIT 1","R1 KIT 2","R4 KIT 1"]
    request += ["RX TAPE 1"]
    payload = f"2 {len(request)}\nKIT 3 2599\nTAPE 2 331\n" + "\n".join(request)
    try:
        completed = subprocess.run([os.environ.get("RETURN_JAVA","java"),"-cp",ROOT/"build","Returns"],
                                   input=payload,text=True,capture_output=True,timeout=8,check=True)
    except subprocess.SubprocessError as error:
        raise RuntimeError("The refund engine failed.") from error
    rows = [line.split("\t") for line in completed.stdout.splitlines()]
    for row in rows:
        for index in (2,4,5):
            row[index] = int(row[index])
    total = sum(row[4] for row in rows)
    return {
        "summary":"Each approved return uses the amount originally paid after promotions and other checkout adjustments.",
        "metrics":[["Total refunded",f"{total} cents"],["Approved requests",sum(row[3]=="Approved" for row in rows)],
                   ["Amount left",f"{2930-total} cents"]],
        "chart":{"title":"Refund per request (USD cents)","points":[
            {"label":row[0],"value":row[4],"detail":f"{row[0]} · {row[3]} · {row[4]} cents"} for row in rows]},
        "table":{"title":"Refund decisions","columns":["Request","Line","Units","Decision","Refund (cents)","Units left"],"rows":rows},
    }
