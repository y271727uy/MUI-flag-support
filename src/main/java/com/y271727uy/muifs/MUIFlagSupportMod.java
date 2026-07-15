package com.y271727uy.muifs;

import net.minecraftforge.fml.common.Mod;

@Mod(MUIFlagSupportMod.MODID)
public final class MUIFlagSupportMod {
    public static final String MODID = "muifs";

    public MUIFlagSupportMod() {
        Config.register();
    }
}
