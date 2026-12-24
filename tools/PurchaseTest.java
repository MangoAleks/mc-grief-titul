package local.titlemenu;

public class PurchaseTest {
    private int balance, debits, grants;
    private boolean owned, reject;
    private Purchase.Result answer(Purchase window, boolean yes) {
        return window.resolve(yes, () -> owned, () -> balance, amount -> {
            debits++;
            if (reject) return false;
            balance -= amount;
            return true;
        }, () -> { owned = true; grants++; });
    }
    private void run() {
        balance = 500;
        Purchase cancelled = new Purchase();
        assert answer(cancelled,false)==Purchase.Result.CANCELLED;
        assert answer(cancelled,true)==Purchase.Result.DUPLICATE;
        balance = 499;
        Purchase insufficient = new Purchase();
        assert answer(insufficient,true)==Purchase.Result.INSUFFICIENT;
        assert balance==499 && debits==0 && grants==0;
        balance = 500;
        assert answer(insufficient,true)==Purchase.Result.DUPLICATE;
        assert balance==500 && debits==0 && grants==0;
        reject = true;
        Purchase rejected = new Purchase();
        assert answer(rejected,true)==Purchase.Result.FAILED;
        assert balance==500 && debits==1 && grants==0;
        reject = false;
        assert answer(rejected,true)==Purchase.Result.DUPLICATE;
        assert balance==500 && debits==1 && grants==0;
        Purchase purchase = new Purchase();
        assert answer(purchase,true)==Purchase.Result.BOUGHT;
        assert balance==0 && grants==1;
        assert answer(purchase,true)==Purchase.Result.DUPLICATE;
        balance = 1500;
        assert answer(new Purchase(),true)==Purchase.Result.ALREADY_OWNED;
        assert balance==1500 && debits==2 && grants==1;
        owned=false;
        assert answer(new Purchase(),true)==Purchase.Result.BOUGHT;
        assert balance==1000 && grants==2;
        System.out.println("Purchase tests passed");
    }
    public static void main(String[] args) {
        if (!PurchaseTest.class.desiredAssertionStatus()) throw new IllegalStateException("Enable assertions");
        new PurchaseTest().run();
    }
}
