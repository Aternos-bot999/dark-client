package sk.klient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public final class More {
    public static final List<Module> ALL = new ArrayList<>();
    public static Module playerEsp, mobEsp, itemEsp, xray;
    private static boolean xrayApplied;
    private static int ticks;

    private static Module add(String name, Consumer<Minecraft> tick, Consumer<Minecraft> off) {
        var m = new Module(name, tick, off);
        ALL.add(m);
        return m;
    }

    private static Module add(String name, Consumer<Minecraft> tick) {
        return add(name, tick, mc -> {});
    }

    private static void setY(Minecraft mc, double y) {
        var v = mc.player.getDeltaMovement();
        mc.player.setDeltaMovement(v.x, y, v.z);
    }

    private static boolean moving(Minecraft mc) {
        var o = mc.options;
        return o.keyUp.isDown() || o.keyDown.isDown() || o.keyLeft.isDown() || o.keyRight.isDown();
    }

    private static void attack(Minecraft mc, Entity e) {
        mc.gameMode.attack(mc.player, e);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    static {
        playerEsp = add("PlayerESP", mc -> {});
        mobEsp = add("MobESP", mc -> {});
        itemEsp = add("ItemESP", mc -> {});

        xray = add("X-Ray", mc -> {
            if (!xrayApplied) {
                xrayApplied = true;
                mc.levelExtractor.allChanged();
            }
        }, mc -> {
            xrayApplied = false;
            mc.levelExtractor.allChanged();
        });

        add("Killaura", mc -> {
            if (mc.player.getAttackStrengthScale(0) < 1) return;
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof Monster m && m.isAlive() && mc.player.distanceTo(m) < Setting.get("Killaura")) {
                    attack(mc, m);
                    break;
                }
            }
        });
        add("TriggerBot", mc -> {
            if (mc.player.getAttackStrengthScale(0) >= 1
                    && mc.hitResult instanceof EntityHitResult hit
                    && hit.getEntity() instanceof Mob) attack(mc, hit.getEntity());
        });
        add("AutoSprint", mc -> {
            if (mc.options.keyUp.isDown()) mc.player.setSprinting(true);
        });
        add("BunnyHop", mc -> {
            if (moving(mc) && mc.player.onGround()) mc.player.jumpFromGround();
        });
        add("HighJump", mc -> {
            if (mc.options.keyJump.isDown() && mc.player.onGround()) setY(mc, Setting.get("HighJump"));
        });
        add("Glide", mc -> {
            if (!mc.player.onGround() && mc.player.getDeltaMovement().y < -Setting.get("Glide")) setY(mc, -Setting.get("Glide"));
        });
        add("Jetpack", mc -> {
            if (mc.options.keyJump.isDown()) setY(mc, Setting.get("Jetpack"));
        });
        add("Dolphin", mc -> {
            if (mc.player.isInWater() && !mc.player.isShiftKeyDown()) setY(mc, Setting.get("Dolphin"));
        });
        add("Parkour", mc -> {
            var p = mc.player;
            if (p.onGround() && moving(mc) && !p.isShiftKeyDown()
                    && mc.level.getBlockState(p.blockPosition().below()).isAir()) p.jumpFromGround();
        });
        add("AutoWalk", mc -> mc.options.keyUp.setDown(true), mc -> mc.options.keyUp.setDown(false));
        add("Sneak", mc -> mc.options.keyShift.setDown(true), mc -> mc.options.keyShift.setDown(false));
        add("AutoMine", mc -> mc.options.keyAttack.setDown(true), mc -> mc.options.keyAttack.setDown(false));
        add("AntiAFK", mc -> {
            if (ticks % (int) Setting.get("AntiAFK") == 0 && mc.player.onGround()) mc.player.jumpFromGround();
        });
        add("AutoRespawn", mc -> {
            if (mc.player.isDeadOrDying()) mc.player.respawn();
        });
        add("AutoTool", mc -> {
            if (!mc.options.keyAttack.isDown() || !(mc.hitResult instanceof BlockHitResult hit)) return;
            var state = mc.level.getBlockState(hit.getBlockPos());
            if (state.isAir()) return;
            var inv = mc.player.getInventory();
            int best = inv.getSelectedSlot();
            for (int i = 0; i < 9; i++) {
                if (inv.getItem(i).getDestroySpeed(state) > inv.getItem(best).getDestroySpeed(state)) best = i;
            }
            inv.setSelectedSlot(best);
        });
        // Len creative: nici bloky okolo nohy a vyssie.
        add("Nuker", mc -> {
            if (!mc.player.isCreative()) return;
            var c = mc.player.blockPosition();
            int r = (int) Setting.get("Nuker");
            for (BlockPos pos : BlockPos.betweenClosed(c.offset(-r, 0, -r), c.offset(r, r, r))) {
                if (!mc.level.getBlockState(pos).isAir()) {
                    mc.gameMode.startDestroyBlock(pos.immutable(), Direction.UP);
                    break;
                }
            }
        });
        add("AntiBlind", mc -> {
            mc.player.removeEffect(MobEffects.BLINDNESS);
            mc.player.removeEffect(MobEffects.DARKNESS);
        });
        add("AntiWobble", mc -> mc.player.removeEffect(MobEffects.NAUSEA));
        add("NoLevitation", mc -> mc.player.removeEffect(MobEffects.LEVITATION));
        add("NoWeather", mc -> {
            mc.level.setRainLevel(0);
            mc.level.setThunderLevel(0);
        });
        add("Derp", mc -> mc.player.setYHeadRot((float) (Math.random() * 360)));
        add("ClickAura", mc -> {
            var e = nearestMonster(mc, Setting.get("ClickAura"));
            if (e != null && mc.options.keyAttack.isDown()
                    && mc.player.getAttackStrengthScale(0) >= 1) attack(mc, e);
        });
        add("MultiAura", mc -> {
            if (mc.player.getAttackStrengthScale(0) < 1) return;
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof Monster m && m.isAlive() && mc.player.distanceTo(m) < Setting.get("MultiAura")) attack(mc, m);
            }
        });
        add("AimAssist", mc -> {
            var e = nearestMonster(mc, Setting.get("AimAssist"));
            if (e != null) look(mc, e);
        });
        add("FightBot", mc -> {
            var e = nearestMonster(mc, Setting.get("FightBot"));
            mc.options.keyUp.setDown(e != null && mc.player.distanceTo(e) > 2.5f);
            if (e == null) return;
            look(mc, e);
            if (mc.player.horizontalCollision && mc.player.onGround()) mc.player.jumpFromGround();
            if (mc.player.distanceTo(e) < 3.5f && mc.player.getAttackStrengthScale(0) >= 1) attack(mc, e);
        }, mc -> mc.options.keyUp.setDown(false));
        add("AutoSword", mc -> {
            if (!mc.options.keyAttack.isDown() || !(mc.hitResult instanceof EntityHitResult)) return;
            var inv = mc.player.getInventory();
            for (int i = 0; i < 9; i++) {
                if (inv.getItem(i).is(ItemTags.SWORDS)) {
                    inv.setSelectedSlot(i);
                    break;
                }
            }
        });
        add("FastLadder", mc -> {
            if (mc.player.onClimbable() && mc.player.horizontalCollision) setY(mc, Setting.get("FastLadder"));
        });
        add("ScaffoldWalk", mc -> {
            if (!(mc.player.getMainHandItem().getItem() instanceof BlockItem)) return;
            var below = mc.player.blockPosition().below();
            if (!mc.level.getBlockState(below).canBeReplaced()) return;
            for (Direction d : Direction.values()) {
                var near = below.relative(d);
                if (!mc.level.getBlockState(near).canBeReplaced()) {
                    use(mc, near, d.getOpposite());
                    break;
                }
            }
        });
        add("AutoFarm", mc -> {
            var c = mc.player.blockPosition();
            int r = (int) Setting.get("AutoFarm");
            for (BlockPos pos : BlockPos.betweenClosed(c.offset(-r, -1, -r), c.offset(r, 1, r))) {
                var state = mc.level.getBlockState(pos);
                if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
                    mc.gameMode.startDestroyBlock(pos.immutable(), Direction.UP);
                    break;
                }
            }
        });
        add("BonemealAura", mc -> {
            if (ticks % 4 != 0 || !mc.player.getMainHandItem().is(Items.BONE_MEAL)) return;
            var c = mc.player.blockPosition();
            int r = (int) Setting.get("BonemealAura");
            for (BlockPos pos : BlockPos.betweenClosed(c.offset(-r, -1, -r), c.offset(r, 1, r))) {
                var state = mc.level.getBlockState(pos);
                if (state.getBlock() instanceof CropBlock crop && !crop.isMaxAge(state)) {
                    use(mc, pos.immutable(), Direction.UP);
                    break;
                }
            }
        });
        add("Throw", mc -> {
            if (mc.options.keyUse.isDown()) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        });
        add("AutoSwitch", mc -> {
            if (ticks % (int) Setting.get("AutoSwitch") == 0) {
                var inv = mc.player.getInventory();
                inv.setSelectedSlot((inv.getSelectedSlot() + 1) % 9);
            }
        });
        add("HeadRoll", mc -> mc.player.setXRot((float) Math.sin(ticks / 3.0) * 90));
        add("MileyCyrus", mc -> mc.options.keyShift.setDown(ticks % (int) Setting.get("MileyCyrus") < Setting.get("MileyCyrus") / 2),
                mc -> mc.options.keyShift.setDown(false));
        add("Panic", mc -> {
            for (Module m : Modules.ALL) if (m.enabled) m.toggle(mc);
            for (Module m : ALL) if (m.enabled) m.toggle(mc);
        });
    }

    private static Entity nearestMonster(Minecraft mc, double range) {
        Entity best = null;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof Monster m && m.isAlive() && mc.player.distanceTo(m) < range) {
                best = m;
                range = mc.player.distanceTo(m);
            }
        }
        return best;
    }

    private static void look(Minecraft mc, Entity e) {
        var d = e.getEyePosition().subtract(mc.player.getEyePosition());
        mc.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
        mc.player.setXRot((float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))));
    }

    private static void use(Minecraft mc, BlockPos pos, Direction face) {
        var at = Vec3.atCenterOf(pos).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(at, face, pos, false));
    }

    public static void tickAll(Minecraft mc) {
        ticks++;
        for (Module m : ALL) m.tick(mc);
    }

    public static boolean glows(Entity e) {
        return (playerEsp.enabled && e instanceof Player)
                || (mobEsp.enabled && e instanceof Mob)
                || (itemEsp.enabled && e instanceof ItemEntity);
    }
}
