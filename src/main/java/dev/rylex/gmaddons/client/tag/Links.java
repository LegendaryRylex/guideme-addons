package dev.rylex.gmaddons.client.tag;

import guideme.PageAnchor;
import guideme.compiler.LinkParser;
import guideme.compiler.PageCompiler;
import guideme.document.LytErrorSink;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.ui.GuideUiHost;
import java.net.URI;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;

final class Links {
    private Links() {}

    static Consumer<GuideUiHost> resolve(
            PageCompiler compiler, LytErrorSink sink, MdxJsxElementFields el, String href) {
        Consumer<GuideUiHost>[] result = new Consumer[1];
        LinkParser.parseLink(compiler, href.trim(), new LinkParser.Visitor() {
            @Override
            public void handlePage(PageAnchor page) {
                result[0] = host -> host.navigateTo(page);
            }

            @Override
            public void handleExternal(URI uri) {
                result[0] = host -> openExternal(uri);
            }

            @Override
            public void handleError(String error) {
                sink.appendError(compiler, error + ": " + href, el);
            }
        });
        return result[0] == null ? null : withSound(result[0]);
    }

    static Consumer<GuideUiHost> withSound(Consumer<GuideUiHost> action) {
        return host -> {
            Minecraft.getInstance()
                    .getSoundManager()
                    .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            action.accept(host);
        };
    }

    private static void openExternal(URI uri) {
        Minecraft minecraft = Minecraft.getInstance();
        Screen previous = minecraft.screen;
        minecraft.setScreen(new ConfirmLinkScreen(
                yes -> {
                    if (yes) {
                        Util.getPlatform().openUri(uri);
                    }
                    minecraft.setScreen(previous);
                },
                uri.toString(),
                true));
    }
}
