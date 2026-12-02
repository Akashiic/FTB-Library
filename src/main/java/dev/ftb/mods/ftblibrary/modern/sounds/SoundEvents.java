package dev.ftb.mods.ftblibrary.modern.sounds;

import java.util.function.Supplier;

/** The modern {@code SoundEvents} the FTB mods play, as their 1.7.10 sound names. */
public final class SoundEvents {

    /** Modern holders: {@code SoundEvents.UI_BUTTON_CLICK.value()}. */
    public static final Holder UI_BUTTON_CLICK = new Holder(SoundEvent.of("gui.button.press"));
    public static final SoundEvent EXPERIENCE_ORB_PICKUP = SoundEvent.of("random.orb");
    public static final SoundEvent NOTE_BLOCK_PLING = SoundEvent.of("note.pling");
    public static final SoundEvent UI_TOAST_IN = SoundEvent.of("random.pop");

    private SoundEvents() {}

    public record Holder(SoundEvent value) implements Supplier<SoundEvent> {

        @Override
        public SoundEvent get() {
            return value;
        }
    }
}
