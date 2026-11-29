package com.ironsuits;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

@Mod(IronMod.MODID)
public class IronMod {
    public static final String MODID = "ironmod";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<Item> ARC_REACTOR = ITEMS.register("arc_reactor",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC).stacksTo(16)) {
                @Override public boolean isFoil(ItemStack stack) { return true; }
            });

    public static final Map<String, RegistryObject<Item>> SUIT_ITEMS = new LinkedHashMap<>();
    static {
        for (Suit s : Suit.values()) {
            for (ArmorItem.Type t : ArmorItem.Type.values()) {
                SUIT_ITEMS.put(s.id + "_" + t.getName(),
                        ITEMS.register(s.id + "_" + t.getName(), () -> new SuitArmorItem(s, t)));
            }
        }
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ironmod"))
                    .icon(() -> new ItemStack(SUIT_ITEMS.get("mark3_helmet").get()))
                    .displayItems((params, out) -> {
                        out.accept(ARC_REACTOR.get());
                        SUIT_ITEMS.values().forEach(o -> out.accept(o.get()));
                    }).build());

    public IronMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::setup);
    }

    private void setup(FMLCommonSetupEvent e) {
        e.enqueueWork(Network::init);
    }
}
