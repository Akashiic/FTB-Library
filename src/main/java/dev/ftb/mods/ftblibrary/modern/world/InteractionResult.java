package dev.ftb.mods.ftblibrary.modern.world;

/**
 * The modern {@code InteractionResult} (MC 26.1) as a plain enum. 1.7.10 events say this with cancellation and
 * {@code Event.Result}: {@link #consumesAction()} means "cancel the vanilla action", {@link #PASS} means "let it be".
 */
public enum InteractionResult {

    SUCCESS,
    SUCCESS_SERVER,
    CONSUME,
    FAIL,
    PASS,
    TRY_WITH_EMPTY_HAND;

    public boolean consumesAction() {
        return this == SUCCESS || this == SUCCESS_SERVER || this == CONSUME;
    }

    public boolean isFailure() {
        return this == FAIL;
    }
}
