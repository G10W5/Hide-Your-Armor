package com.glow.hidearmor.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Gates MC 26.1.2-only head item translucency mixins so they skip cleanly on MC 26.2,
 * where SubmitNodeStorage$ItemSubmit was replaced by FeatureRenderPhase.
 */
public class HideArmorMixinPlugin implements IMixinConfigPlugin {

    private static final boolean HAS_26_1_ITEM_SUBMIT = HideArmorMixinPlugin.class.getClassLoader()
            .getResource("net/minecraft/client/renderer/SubmitNodeStorage$ItemSubmit.class") != null;

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith(".ItemFeatureRendererMixin")
                || mixinClassName.endsWith(".SubmitHeadItem261Mixin")) {
            return HAS_26_1_ITEM_SUBMIT;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
