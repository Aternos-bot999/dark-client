package sk.klient;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class Modules {
    public static final Module FLIGHT = new Module("Flight", mc -> {
        var a = mc.player.getAbilities();
        a.mayfly = true;
        a.setFlyingSpeed((float) Setting.get("Flight"));
    }, mc -> {
        var p = mc.player;
        var a = p.getAbilities();
        a.setFlyingSpeed(0.05f);
        if (!p.isCreative() && !p.isSpectator()) {
            a.mayfly = false;
            a.flying = false;
        }
    });

    // Funguje len v singleplayeri: upravuje hraca na internom serveri.
    public static final Module NO_FALL = new Module("NoFall", mc -> {
        var server = mc.getSingleplayerServer();
        if (server == null) return;
        var id = mc.player.getUUID();
        server.execute(() -> {
            var sp = server.getPlayerList().getPlayer(id);
            if (sp != null) sp.resetFallDistance();
        });
    }, mc -> {});

    public static final Module SPEED = new Module("SpeedHack", mc -> {
        var p = mc.player;
        var o = mc.options;
        double forward = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
        double side = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0);
        if (!p.onGround() || (forward == 0 && side == 0)) return;
        double angle = Math.toRadians(p.getYRot()) - Math.atan2(side, forward);
        double speed = Setting.get("SpeedHack");
        p.setDeltaMovement(-Math.sin(angle) * speed, p.getDeltaMovement().y, Math.cos(angle) * speed);
    }, mc -> {});

    public static final Module STEP = new Module("Step",
            mc -> setStep(mc, Setting.get("Step")), mc -> setStep(mc, 0.6));

    public static final Module JESUS = new Module("Jesus", mc -> {
        var p = mc.player;
        if (p.isInWater() && !p.isShiftKeyDown()) {
            var v = p.getDeltaMovement();
            p.setDeltaMovement(v.x, Setting.get("Jesus"), v.z);
        }
    }, mc -> {});

    public static final Module SPIDER = new Module("Spider", mc -> {
        var p = mc.player;
        if (p.horizontalCollision) {
            var v = p.getDeltaMovement();
            p.setDeltaMovement(v.x, Setting.get("Spider"), v.z);
        }
    }, mc -> {});

    public static final Module FULLBRIGHT = new Module("Fullbright",
            mc -> mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false)),
            mc -> mc.player.removeEffect(MobEffects.NIGHT_VISION));

    public static final List<Module> ALL =
            List.of(FLIGHT, NO_FALL, SPEED, STEP, JESUS, SPIDER, FULLBRIGHT);

    private static void setStep(Minecraft mc, double value) {
        var attr = mc.player.getAttribute(Attributes.STEP_HEIGHT);
        if (attr != null) attr.setBaseValue(value);
    }
}
