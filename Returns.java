import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Scanner;

public final class Returns {
    record Line(String id, int units, long paidCents) {}
    record Request(String id, String item, int units) {}
    record Decision(Request request, String state, long cents, int remaining) {}

    static List<Decision> replay(List<Line> lines, List<Request> requests) {
        if (lines.size()>100 || requests.size()>1000) throw new IllegalArgumentException("Replay limit exceeded.");
        Map<String,Line> catalog=new HashMap<>();
        Map<String,Integer> returned=new HashMap<>();
        Map<String,Request> seen=new HashMap<>();
        List<Decision> result=new ArrayList<>();
        for (Line line : lines) {
            if (line.units()<1 || line.units()>100_000 || line.paidCents()<0 || line.paidCents()>1_000_000_000L ||
                !validId(line.id()) || catalog.putIfAbsent(line.id(),line)!=null)
                throw new IllegalArgumentException("Invalid order line.");
        }
        for (Request request : requests) {
            if (!validId(request.id()) || !validId(request.item()) || request.units()<1 || request.units()>100_000)
                throw new IllegalArgumentException("Invalid return request.");
            Line line=catalog.get(request.item());
            int already=returned.getOrDefault(request.item(),0);
            int left=line==null?0:line.units()-already;
            Request original=seen.putIfAbsent(request.id(),request);
            if (original!=null) {
                result.add(new Decision(request,original.equals(request)?"Duplicate":"Conflicting replay",0,left));
            } else if (line==null || request.units()>left) {
                result.add(new Decision(request,line==null?"Unknown line":"Quantity exceeds order",0,left));
            } else {
                int now=already+request.units();
                long cents=line.paidCents()*now/line.units()-line.paidCents()*already/line.units();
                returned.put(request.item(),now);
                result.add(new Decision(request,"Approved",cents,left-request.units()));
            }
        }
        return result;
    }

    private static boolean validId(String value) {
        return value!=null && value.matches("[A-Za-z0-9_-]{1,40}");
    }

    public static void main(String[] args) {
        try (Scanner input=new Scanner(System.in)) {
            int lines=input.nextInt(), requests=input.nextInt();
            if (lines<0 || lines>100 || requests<0 || requests>1000)
                throw new IllegalArgumentException("Replay limit exceeded.");
            List<Line> order=new ArrayList<>();
            List<Request> events=new ArrayList<>();
            for (int index=0;index<lines;index++) order.add(new Line(input.next(),input.nextInt(),input.nextLong()));
            for (int index=0;index<requests;index++) events.add(new Request(input.next(),input.next(),input.nextInt()));
            if (input.hasNext()) throw new IllegalArgumentException("Unexpected input at end of replay.");
            for (Decision row:replay(order,events)) {
                Request request=row.request();
                System.out.printf("%s	%s	%d	%s	%d	%d%n",
                    request.id(),request.item(),request.units(),row.state(),row.cents(),row.remaining());
            }
        }
    }
}
