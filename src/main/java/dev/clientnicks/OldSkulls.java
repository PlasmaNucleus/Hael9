package dev.clientnicks;

import net.minecraft.client.model.object.skull.DragonHeadModel;
import net.minecraft.client.renderer.special.PlayerHeadSpecialRenderer;
import net.minecraft.client.renderer.special.SkullSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Vector3f;

/**
 * Skulls with the size and place that 1.8.9 gave them. This moves the 3D model and does not shrink the
 * finished picture of it, so the smaller skulls are as sharp as every other item.
 *
 * <p>The numbers come from the item models of 1.8.9's skulls, converted to how 26.3 places items.
 */
public final class OldSkulls {
    public static final String FEATURE = "skulls";
    public static final String SIZE = "oldSkullSize";
    public static final String HOLD = "oldSkullHold";

    /** 1.8.9: scale 0.7 of a block that is 10 pixels wide in a slot, so 7 pixels. 26.3 draws 8. */
    private static final ItemTransform SLOT = transform(30, 45, 0, 0, 3.0311f, 1.75f, 0.875f);
    /** 1.8.9: 0.22 blocks wide and facing away from you. 26.3 draws 0.5, facing you. */
    private static final ItemTransform FIRST_PERSON = transform(0, -135, 0, 0, 1.76f, 0, 0.44f);
    /** 1.8.9: 0.25 blocks wide, as in 26.3, but turned and closer to the hand. */
    private static final ItemTransform THIRD_PERSON = transform(-90, -45, 180, 0, 2, 3, 0.5f);

    private OldSkulls() {
    }

    /** Rotation in degrees and position in pixels, as in an item's model file. Left hands are mirrored by Minecraft. */
    private static ItemTransform transform(float turnX, float turnY, float turnZ, float x, float y, float z, float scale) {
        return new ItemTransform(new Vector3f(turnX, turnY, turnZ), new Vector3f(x, y, z).div(16), new Vector3f(scale));
    }

    /**
     * Where 1.8.9 drew an item with this model, or null to leave it where it is. Skulls in the hands of
     * armor stands are decorations that the server put in their place, so those stay.
     */
    public static ItemTransform place(SpecialModelRenderer<?> model, ItemDisplayContext context, ItemOwner holder) {
        if (!VisualSettings.get(FEATURE) || !isSkull(model)) {
            return null;
        }
        return switch (context) {
            case GUI -> AddonOptions.yes(SIZE) ? SLOT : null;
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> AddonOptions.yes(HOLD) ? FIRST_PERSON : null;
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND ->
                    AddonOptions.yes(HOLD) && !(holder instanceof ArmorStand) ? THIRD_PERSON : null;
            default -> null;
        };
    }

    /** Dragon heads are newer than 1.8.9 and much bigger than a skull, so they keep their own place. */
    private static boolean isSkull(SpecialModelRenderer<?> model) {
        return model instanceof PlayerHeadSpecialRenderer
                || model instanceof SkullSpecialRenderer skull && !(skull.model instanceof DragonHeadModel);
    }
}
