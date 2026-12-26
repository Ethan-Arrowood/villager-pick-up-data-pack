import java.util.*;
import java.util.function.Consumer;
import net.minecraft.advancements.predicates.NbtPredicate;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.*;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.*;

/**
 * Runs the pack in Minecraft's own game test server, with a mock player sending real click packets.
 * Each test has its own environment so they run one at a time: mock players share a name, and so a score.
 */
public class PickupTests {
    public static void main(String[] args) throws Exception {
        TestFunctionLoader.registerLoader(new TestFunctionLoader() {
            public void load(java.util.function.BiConsumer<ResourceKey<Consumer<GameTestHelper>>, Consumer<GameTestHelper>> out) {
                Map<String, Consumer<Ctx>> tests = new LinkedHashMap<>();
                tests.put("round_trip", PickupTests::roundTrip);
                tests.put("ignored_clicks", PickupTests::ignoredClicks);
                tests.put("guards", PickupTests::guards);
                tests.put("workstation", PickupTests::workstation);
                tests.put("oddities", PickupTests::oddities);
                tests.forEach((name, body) -> out.accept(
                    ResourceKey.create(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath("villager_pickup_test", name)),
                    h -> body.accept(new Ctx(h))));
            }
        });
        net.minecraft.gametest.Main.main(args);
    }

    static final String RICH = "VillagerData:{profession:'minecraft:librarian',level:3,type:'minecraft:snow'},VillagerDataFinalized:1b,Xp:77,"
        + "Health:13f,CustomName:\"It's \\\"Bob\\\" \\\\ é\",PersistenceRequired:1b,Tags:['other_pack'],data:{other:5},"
        + "equipment:{head:{id:'minecraft:golden_helmet',count:1}},drop_chances:{head:2f},"
        + "Offers:{Recipes:[{buy:{id:'minecraft:emerald',count:30},buyB:{id:'minecraft:book',count:1},"
        + "sell:{id:'minecraft:enchanted_book',count:1,components:{'minecraft:stored_enchantments':{'minecraft:mending':1}}},"
        + "uses:4,maxUses:12,xp:5,priceMultiplier:0.2f,demand:2,rewardExp:1b}]}";

    static void roundTrip(Ctx c) {
        ServerPlayer p = c.p;
        int[] u = UUIDUtil.uuidToIntArray(p.getUUID());
        String gossip = ",Gossips:[{Type:'major_positive',Value:20,Target:[I;" + u[0] + "," + u[1] + "," + u[2] + "," + u[3] + "]}]";
        Villager[] v = { c.villager(2, RICH + gossip) };
        CompoundTag[] before = new CompoundTag[1];
        int[] discount = new int[1], eggSize = new int[1];
        c.then(2, () -> {
            before[0] = c.nbt(v[0]);
            c.click(v[0], true);
            c.check(!v[0].isAlive(), "original villager is gone");
            c.check(c.holdsEgg(), "player holds the egg");
            System.out.println("EGG NAME: " + p.getMainHandItem().getHoverName().getString() + " LORE: " + p.getMainHandItem().get(DataComponents.LORE));
            eggSize[0] = p.getMainHandItem().get(DataComponents.CUSTOM_DATA).toString().length();
            c.use(2); // held right-click
            c.check(c.villagers().isEmpty(), "a held click doesn't place the egg");
        });
        c.then(15, () -> {
            c.check(c.items().isEmpty(), "equipment didn't drop: " + c.items());
            c.use(2);
            c.check(c.villagers().size() == 1, "egg places one villager, got " + c.villagers().size());
            c.check(p.getMainHandItem().isEmpty(), "egg was used up");
            Villager n = c.villagers().get(0);
            CompoundTag a = c.nbt(n);
            for (String k : List.of("VillagerData", "Xp", "Offers", "Gossips", "CustomName", "equipment", "drop_chances", "Health", "PersistenceRequired", "Tags", "Age", "FoodLevel"))
                c.check(Objects.equals(before[0].get(k), a.get(k)), k + " kept: " + before[0].get(k) + " -> " + a.get(k));
            c.check(a.toString().contains("other:5"), "other packs' data kept");
            c.check(!n.getUUID().equals(v[0].getUUID()), "new UUID");
            n.setNoAi(true);
            v[0] = n;
        });
        c.then(2, () -> { c.click(v[0], false); discount[0] = v[0].getOffers().get(0).getSpecialPriceDiff();
            c.check(discount[0] < 0, "gossip discount applies: " + discount[0]); p.closeContainer(); });
        c.then(2, () -> { c.click(v[0], true); c.check(c.holdsEgg(), "second pickup"); 
            int s = p.getMainHandItem().get(DataComponents.CUSTOM_DATA).toString().length();
            c.check(s < eggSize[0] + 200, "egg data doesn't nest: " + eggSize[0] + " -> " + s); });
        c.then(15, () -> { c.use(2); c.check(c.villagers().size() == 1, "second placement"); v[0] = c.villagers().get(0); v[0].setNoAi(true);
            c.check(v[0].getOffers().get(0).getSpecialPriceDiff() == 0, "discount isn't baked into the offer"); });
        c.then(2, () -> { c.click(v[0], false); c.check(v[0].getOffers().get(0).getSpecialPriceDiff() == discount[0], "discount doesn't stack"); });
        c.done();
    }

    static void ignoredClicks(Ctx c) {
        Villager v = c.villager(2, "NoAI:1b," + RICH);
        c.then(2, () -> { c.click(v, false); c.check(v.isAlive() && c.p.getMainHandItem().isEmpty(), "normal click trades"); c.p.closeContainer(); });
        c.then(2, () -> { c.hold(new ItemStack(Items.EMERALD)); c.click(v, true); c.check(v.isAlive() && c.p.getMainHandItem().is(Items.EMERALD), "full hand doesn't pick up"); c.p.closeContainer(); });
        c.then(2, () -> { c.hold(ItemStack.EMPTY); c.click(v, true); c.check(c.holdsEgg(), "works again afterwards"); });
        c.done();
    }

    static void guards(Ctx c) {
        Villager v = c.villager(2, RICH);
        BlockPos sp = c.at(3).above();
        c.then(2, () -> { c.click(v, true); c.look(new Vec3(c.p.getX(), c.p.getY() + 20, c.p.getZ())); });
        c.then(15, () -> { c.check(!c.locked(), "unlocks when safe"); c.cmd("setblock " + c.s(sp) + " minecraft:spawner"); c.look(Vec3.atCenterOf(sp)); });
        c.then(2, () -> { c.check(c.locked(), "locks at a spawner"); c.useOn(sp, Direction.WEST);
            c.check(c.holdsEgg(), "egg survives"); c.check(!c.spawnsVillagers(sp), "spawner unchanged");
            ItemStack egg = c.p.getMainHandItem().copy(); c.hold(new ItemStack(Items.VILLAGER_SPAWN_EGG)); c.useOn(sp, Direction.WEST);
            c.check(c.spawnsVillagers(sp), "control: a plain egg does change the spawner"); c.hold(egg);
            c.cmd("setblock " + c.s(sp) + " minecraft:air"); });
        Villager[] o = new Villager[1];
        c.then(2, () -> { o[0] = c.villager(2, "NoAI:1b," + RICH); c.look(o[0].getBoundingBox().getCenter()); });
        c.then(2, () -> { c.check(c.locked(), "locks at a villager"); c.click(o[0], true); c.check(c.holdsEgg() && c.villagers().size() == 1, "no baby, egg kept"); c.p.closeContainer();
            ItemStack egg = c.p.getMainHandItem().copy(); c.hold(new ItemStack(Items.VILLAGER_SPAWN_EGG)); c.click(o[0], false);
            c.check(c.villagers().size() == 2, "control: a plain egg does make a baby"); c.hold(egg); c.villagers().forEach(Entity::discard); });
        // Off hand
        c.then(2, () -> { ItemStack s = c.p.getMainHandItem().copy(); c.hold(ItemStack.EMPTY); c.p.setItemInHand(InteractionHand.OFF_HAND, s); c.look(Vec3.atCenterOf(c.at(4))); });
        c.then(2, () -> { ItemStack s = c.p.getOffhandItem(); c.check(s.has(DataComponents.ENTITY_DATA), "off hand unlocks"); });
        c.done();
    }

    static void workstation(Ctx c) {
        BlockPos job = c.at(3);
        c.cmd("setblock " + c.s(job) + " minecraft:lectern");
        for (Direction d : new Direction[] { Direction.NORTH, Direction.SOUTH }) c.cmd("setblock " + c.s(c.at(2).relative(d)) + " minecraft:glass");
        c.cmd("setblock " + c.s(c.at(1)) + " minecraft:glass"); // keep it from wandering off
        c.cmd("time set 2000");
        Villager v = c.villager(2, "VillagerData:{profession:'minecraft:none',level:1,type:'minecraft:plains'}");
        c.seq.thenWaitUntil(() -> { if (!c.nbt(v).toString().contains("librarian")) c.h.fail("waiting for a job"); });
        c.then(1, () -> { c.check(!c.free(job), "lectern claimed"); c.click(v, true);
            c.check(c.holdsEgg(), "picked up"); c.check(c.free(job), "lectern freed"); });
        c.done();
    }

    static void oddities(Ctx c) {
        Villager[] v = { c.villager(2, "Age:-5000,VillagerData:{profession:'minecraft:none',level:1,type:'minecraft:desert'},NoAI:1b") };
        c.then(2, () -> { c.click(v[0], true); c.check(c.holdsEgg(), "baby picked up"); System.out.println("BABY: " + c.p.getMainHandItem().getHoverName().getString() + " " + c.p.getMainHandItem().get(DataComponents.LORE)); });
        c.then(15, () -> { c.use(2); c.check(c.villagers().size() == 1 && c.villagers().get(0).isBaby(), "still a baby"); c.villagers().get(0).discard(); c.hold(ItemStack.EMPTY); });
        c.then(2, () -> { v[0] = c.villager(2, "NoAI:1b," + RICH); v[0].setLeashedTo(c.p, true); });
        c.then(2, () -> { c.click(v[0], true); c.check(c.holdsEgg() && !v[0].isAlive(), "leashed villager picked up"); });
        c.then(5, () -> { c.check(c.items().size() == 1 && c.items().get(0).getItem().is(Items.LEAD), "one lead drops: " + c.items()); });
        // Two villagers crammed side by side: the one clicked must be the one taken.
        c.then(2, () -> { c.hold(ItemStack.EMPTY); c.villagers().forEach(Entity::discard); });
        Villager[] two = new Villager[2];
        c.then(2, () -> { two[0] = c.villager(2, "NoAI:1b," + RICH); two[1] = c.villager(3, "NoAI:1b," + RICH); c.click(two[0], true); c.check(!two[0].isAlive() && two[1].isAlive(), "front villager taken, back one left"); });
        c.done();
    }

    static class Ctx {
        final GameTestHelper h; final ServerLevel level; final ServerPlayer p; final GameTestSequence seq; final BlockPos o;
        Ctx(GameTestHelper h) {
            this.h = h; level = h.getLevel(); o = h.absolutePos(new BlockPos(0, 1, 0));
            cmd("fill " + s(o.offset(-2, -1, -3)) + " " + s(o.offset(7, -1, 3)) + " minecraft:stone");
            cmd("fill " + s(o.offset(-2, 0, -3)) + " " + s(o.offset(7, 5, 3)) + " minecraft:air");
            p = h.makeMockServerPlayerInLevel();
            p.setGameMode(GameType.SURVIVAL);
            acceptTeleport();
            p.snapTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0, 0);
            p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
            seq = h.startSequence();
        }
        /** Until the client accepts its login teleport, the server ignores its block clicks. */
        void acceptTeleport() {
            try {
                var id = net.minecraft.server.network.ServerGamePacketListenerImpl.class.getDeclaredField("awaitingTeleport");
                id.setAccessible(true);
                p.connection.handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(id.getInt(p.connection), p.getX(), p.getY(), p.getZ(), 0, 0));
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        }
        boolean spawnsVillagers(BlockPos b) { return level.getBlockEntity(b).saveWithoutMetadata(level.registryAccess()).toString().contains("villager"); }
        void then(int ticks, Runnable r) { seq.thenExecuteAfter(ticks, r); }
        void done() { seq.thenExecute(() -> { villagers().forEach(Entity::discard); level.getServer().getPlayerList().remove(p); }).thenSucceed(); }
        boolean free(BlockPos b) { return level.getPoiManager().getCountInRange(t -> true, b, 1, net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.HAS_SPACE) == 1; }
        BlockPos at(int x) { return o.offset(x, 0, 0); }
        String s(BlockPos b) { return b.getX() + " " + b.getY() + " " + b.getZ(); }
        void cmd(String s) { level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withSuppressedOutput(), s); }
        CompoundTag nbt(Entity e) { return NbtPredicate.getEntityTagToCompare(e); }
        AABB area() { return new AABB(o).inflate(9); }
        List<Villager> villagers() { return level.getEntitiesOfClass(Villager.class, area(), Entity::isAlive); }
        List<ItemEntity> items() { return level.getEntitiesOfClass(ItemEntity.class, area()); }
        Villager villager(int x, String nbt) {
            Set<Villager> old = new HashSet<>(villagers());
            cmd("summon minecraft:villager " + s(at(x)) + " {" + nbt + "}");
            return villagers().stream().filter(v -> !old.contains(v)).findFirst().orElseThrow(() -> new IllegalStateException("summon failed"));
        }
        void hold(ItemStack s) { p.setItemInHand(InteractionHand.MAIN_HAND, s); }
        boolean holdsEgg() { return p.getMainHandItem().is(Items.VILLAGER_SPAWN_EGG); }
        boolean locked() { return holdsEgg() && !p.getMainHandItem().has(DataComponents.ENTITY_DATA); }
        void look(Vec3 t) { p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, t); }
        void click(Entity e, boolean sneak) {
            p.setShiftKeyDown(sneak);
            p.setPose(sneak ? Pose.CROUCHING : Pose.STANDING);
            look(e.getBoundingBox().getCenter());
            p.connection.handleInteract(new ServerboundInteractPacket(e.getId(), InteractionHand.MAIN_HAND, Vec3.ZERO, sneak));
        }
        void use(int x) { look(Vec3.atBottomCenterOf(at(x))); useOn(at(x).below(), Direction.UP); }
        void useOn(BlockPos b, Direction d) {
            p.setShiftKeyDown(false);
            p.setPose(Pose.STANDING);
            p.connection.handleUseItemOn(new ServerboundUseItemOnPacket(InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(b).relative(d, 0.5), d, b, false), 0));
        }
        void check(boolean ok, String what) { System.out.println((ok ? "  ok   " : "  FAIL ") + what); if (!ok) h.fail(what); }
    }
}
