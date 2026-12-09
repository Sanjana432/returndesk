import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class Checks {
    public static void main(String[] args) {
        Random rng=new Random(55);
        for (int trial=0;trial<300;trial++) {
            int units=rng.nextInt(99)+1;
            long paid=rng.nextInt(10000);
            var order=List.of(new Returns.Line("Line",units,paid));
            var requests=new ArrayList<Returns.Request>();
            for (int left=units;left>0;) {
                int amount=rng.nextInt(left)+1;
                var command=new Returns.Request("R"+requests.size(),"Line",amount);
                requests.add(command);
                requests.add(command);
                left-=amount;
            }
            var result=Returns.replay(order,requests);
            require(result.stream().mapToLong(Returns.Decision::cents).sum()==paid);
            require(result.getLast().remaining()==0);
            for (int index=1;index<result.size();index+=2) require(result.get(index).state().equals("Duplicate"));
        }
        System.out.println("300 full-return sequences reconcile to the original paid amount.");
    }

    private static void require(boolean condition) {
        if (!condition) throw new AssertionError("Refunds failed to reconcile.");
    }
}
