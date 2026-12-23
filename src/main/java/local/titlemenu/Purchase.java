package local.titlemenu;

import java.util.function.BooleanSupplier;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;

/** One confirmation window, processed on the server thread. */
final class Purchase {
    static final int PRICE = 500;
    enum Result { CANCELLED, ALREADY_OWNED, INSUFFICIENT, FAILED, BOUGHT, DUPLICATE }
    private boolean resolved;

    Result resolve(boolean yes, BooleanSupplier owned, IntSupplier balance,
                   IntPredicate debit, Runnable grant) {
        if (resolved) return Result.DUPLICATE;
        resolved = true;
        if (!yes) return Result.CANCELLED;
        if (owned.getAsBoolean()) return Result.ALREADY_OWNED;
        if (balance.getAsInt() < PRICE) return Result.INSUFFICIENT;
        if (!debit.test(PRICE)) return Result.FAILED;
        grant.run();
        return Result.BOUGHT;
    }
}
