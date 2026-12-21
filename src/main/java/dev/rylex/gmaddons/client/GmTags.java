package dev.rylex.gmaddons.client;

import dev.rylex.gmaddons.client.tag.AccordionTag;
import dev.rylex.gmaddons.client.tag.AudioTag;
import dev.rylex.gmaddons.client.tag.BadgeTag;
import dev.rylex.gmaddons.client.tag.BoxTag;
import dev.rylex.gmaddons.client.tag.BreadcrumbsTag;
import dev.rylex.gmaddons.client.tag.ButtonTag;
import dev.rylex.gmaddons.client.tag.CalloutTag;
import dev.rylex.gmaddons.client.tag.CardTag;
import dev.rylex.gmaddons.client.tag.CarouselTag;
import dev.rylex.gmaddons.client.tag.CodeTag;
import dev.rylex.gmaddons.client.tag.ContentsTag;
import dev.rylex.gmaddons.client.tag.DetailsTag;
import dev.rylex.gmaddons.client.tag.GridTag;
import dev.rylex.gmaddons.client.tag.IconTag;
import dev.rylex.gmaddons.client.tag.ImageTag;
import dev.rylex.gmaddons.client.tag.ItemStatsTag;
import dev.rylex.gmaddons.client.tag.LockedTag;
import dev.rylex.gmaddons.client.tag.PageNavTag;
import dev.rylex.gmaddons.client.tag.ProgressTag;
import dev.rylex.gmaddons.client.tag.SpanTag;
import dev.rylex.gmaddons.client.tag.SpoilerTag;
import dev.rylex.gmaddons.client.tag.StepsTag;
import dev.rylex.gmaddons.client.tag.StyleTag;
import dev.rylex.gmaddons.client.tag.TableTag;
import dev.rylex.gmaddons.client.tag.TabsTag;
import dev.rylex.gmaddons.client.tag.TooltipTag;
import guideme.compiler.TagCompiler;
import guideme.extensions.ExtensionCollection;
import java.util.List;
import java.util.function.Supplier;

public final class GmTags {
    private static final List<Supplier<TagCompiler>> TAGS = List.of(
            BoxTag::new,
            SpanTag::new,
            ImageTag::new,
            TooltipTag::new,
            ContentsTag::new,
            DetailsTag::new,
            StyleTag::new,
            TabsTag::new,
            TableTag::new,
            GridTag::new,
            CardTag::new,
            CalloutTag::new,
            ButtonTag::new,
            BadgeTag::new,
            AccordionTag::new,
            CarouselTag::new,
            SpoilerTag::new,
            CodeTag::new,
            IconTag::new,
            StepsTag::new,
            ProgressTag::new,
            PageNavTag::new,
            BreadcrumbsTag::new,
            LockedTag::new,
            ItemStatsTag::new,
            AudioTag::new);

    private GmTags() {}

    public static ExtensionCollection.Builder addTo(ExtensionCollection.Builder builder) {
        for (Supplier<TagCompiler> tag : TAGS) {
            builder.add(TagCompiler.EXTENSION_POINT, tag.get());
        }
        return builder;
    }
}
