package dev.pixy.capes.client;

import dev.pixy.capes.config.CapeType;
import dev.pixy.capes.config.PixyConfig;
import dev.pixy.capes.physics.CapeSpring;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

/**
 * Applies the cosmetic cape + physics to the local user's avatar.
 *
 * Identification is by profile UUID, NOT by "is local player entity". Flashback replays render the
 * recorded player as a separate entity that carries the real UUID, and it goes through the same
 * AvatarRenderer, so this one path covers live play and replay playback/export.
 */
public final class CapeManager {
    private static final Map<CapeType, ClientAsset.ResourceTexture> TEXTURES = new EnumMap<>(CapeType.class);
    private static final CapeSpring SPRING = new CapeSpring();

    static {
        for (CapeType t : CapeType.values()) TEXTURES.put(t, new ClientAsset.ResourceTexture(t.assetId));
    }

    private CapeManager() {}

    public static void apply(Avatar avatar, AvatarRenderState state, float partialTick) {
        PixyConfig cfg = PixyConfig.get();
        if (!cfg.enabled) return;
        UUID self = Minecraft.getInstance().getUser().getProfileId();
        if (self == null || !self.equals(avatar.getUUID())) return;
        if (state.isInvisible) return;

        LivingEntity e = (LivingEntity) avatar;

        // 1) swap in our cape texture (vanilla cape layer only draws when skin.cape() != null)
        PlayerSkin old = state.skin;
        state.skin = new PlayerSkin(old.body(), TEXTURES.get(cfg.capeType()), old.elytra(), old.model(), old.secure());

        // 2) replace vanilla cape motion values with the spring simulation
        float time = e.tickCount + partialTick;
        double vx = e.getX() - e.xo, vy = e.getY() - e.yo, vz = e.getZ() - e.zo;
        float yaw = Mth.rotLerp(partialTick, e.yBodyRotO, e.yBodyRot);
        SPRING.step(e.getId(), time, vx, vy, vz, yaw,
                e.walkAnimation.speed(partialTick), e.walkAnimation.position(partialTick), e.isCrouching());
        state.capeFlap = SPRING.flap();
        state.capeLean = SPRING.lean();
        state.capeLean2 = SPRING.lean2();
    }
}
