# ReturnDesk

ReturnDesk replays merchandise returns against finalized paid amounts. Its Java engine tracks refunded units, rejects conflicting or excessive attempts, and outputs exact cents with an audit row for each request.

~~~sh
javac -d build Returns.java Checks.java
java -cp build Checks
python -m unittest -v
python app.py
~~~

Open http://127.0.0.1:8106. A 2,599-cent line purchased in three units refunds 866, 866, and 867 cents. A whole-line return reaches the same total. Use **Retries and over-return** to inspect copies and conflicting requests that change neither quantity nor paid amount.

The engine computes each refund as a difference between two rounded cumulative amounts. Those differences telescope, so the final full-return total matches the original paid cents independent of request grouping. Replayed request IDs are deduplicated within an order. Tests include 300 seeded return sequences and adapter checks for exact amounts.

The order input already includes checkout adjustments. The engine does not calculate local taxes, shipping policy, inventory disposition, or payment authorization. It runs a deterministic single-order replay, so payment providers and concurrent durable processing are outside the example.
