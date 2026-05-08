package com.example.agtmod.client.font;


import com.example.agtmod.mixin.FontAccessor;
import com.example.agtmod.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.common.MinecraftForge;
import org.joml.Matrix4f;
import java.util.function.Function;

// 仅客户端
@net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
public class CustomDynamicFont extends Font{
    /**
     * 为 true 时，tooltip 自绘等场景按传入颜色渲染，不套用彩虹覆盖逻辑。
     */
    private static final ThreadLocal<Boolean> USE_EXPLICIT_COLORS = ThreadLocal.withInitial(() -> false);

    public static void runWithExplicitColors(Runnable runnable) {
        USE_EXPLICIT_COLORS.set(true);
        try {
            runnable.run();
        } finally {
            USE_EXPLICIT_COLORS.set(false);
        }
    }

    public static final CustomDynamicFont customDynamicFont;
    public static final FontManager fontManager;
    
    static{
        MinecraftAccessor mc =(MinecraftAccessor) Minecraft.getInstance();
        fontManager = mc.getFontManager();
        FontAccessor f = (FontAccessor) fontManager.createFont();
        customDynamicFont = new CustomDynamicFont(f.getFonts(),true);
    }

    // 构造方法：必须和原版保持一致（用于Forge/游戏初始化）
    public CustomDynamicFont(Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.gui.font.FontSet> pFonts, boolean pFilterFishyGlyphs) {
        super(pFonts, pFilterFishyGlyphs);
        MinecraftForge.EVENT_BUS.register(this);
    }

    // ===================== 核心：动态颜色生成方法 =====================
    /**
     * 生成动态颜色（彩虹色/随时间+文字X坐标渐变）
     * @param originalColor 原版颜色
     * @param x 文字X坐标
     * @return 新的ARGB颜色
     */
    private int getDynamicColor(int originalColor, float x) {
        // 如果原版有自定义颜色（非白色），可以选择保留/覆盖
        // 这里选择：覆盖为动态彩虹色（保留透明度）
        int alpha = originalColor & 0xFF000000;

        // 时间因子（让颜色动起来）
        long time = System.currentTimeMillis();
        // 彩虹色算法：HSL 转 RGB
        float hue = (time % 10000) / 10000.0f + (x / 50.0f); // 随时间+位置变化
        int rgb = java.awt.Color.HSBtoRGB(hue % 1, 0.8f, 0.8f);

        // 合并透明度 + 动态RGB
        return alpha | (rgb & 0x00FFFFFF);
    }

    // ===================== 重写所有渲染入口方法，拦截颜色 =====================

    /**
     * 渲染 普通字符串
     */
    @Override
    public int drawInBatch(String pText, float pX, float pY, int pColor, boolean pDropShadow, Matrix4f pMatrix, MultiBufferSource pBuffer, DisplayMode pDisplayMode, int pBackgroundColor, int pPackedLightCoords) {
        int outColor = USE_EXPLICIT_COLORS.get() ? pColor : getDynamicColor(pColor, pX);
        return super.drawInBatch(pText, pX, pY, outColor, pDropShadow, pMatrix, pBuffer, pDisplayMode, pBackgroundColor, pPackedLightCoords);
    }

    /**
     * 渲染 Component（聊天、物品名称、界面文字）
     */
    @Override
    public int drawInBatch(Component pText, float pX, float pY, int pColor, boolean pDropShadow, Matrix4f pMatrix, MultiBufferSource pBuffer, DisplayMode pDisplayMode, int pBackgroundColor, int pPackedLightCoords) {
        int outColor = USE_EXPLICIT_COLORS.get() ? pColor : getDynamicColor(pColor, pX);
        return super.drawInBatch(pText, pX, pY, outColor, pDropShadow, pMatrix, pBuffer, pDisplayMode, pBackgroundColor, pPackedLightCoords);
    }

    /**
     * 渲染 格式化字符序列
     */
    @Override
    public int drawInBatch(FormattedCharSequence pText, float pX, float pY, int pColor, boolean pDropShadow, Matrix4f pMatrix, MultiBufferSource pBuffer, DisplayMode pDisplayMode, int pBackgroundColor, int pPackedLightCoords) {
        int outColor = USE_EXPLICIT_COLORS.get() ? pColor : getDynamicColor(pColor, pX);
        return super.drawInBatch(pText, pX, pY, outColor, pDropShadow, pMatrix, pBuffer, pDisplayMode, pBackgroundColor, pPackedLightCoords);
    }
}
