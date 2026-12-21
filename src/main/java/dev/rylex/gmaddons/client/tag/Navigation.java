package dev.rylex.gmaddons.client.tag;

import guideme.navigation.NavigationNode;
import guideme.navigation.NavigationTree;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

final class Navigation {
    private Navigation() {}

    static List<NavigationNode> pagesInOrder(NavigationTree tree) {
        List<NavigationNode> result = new ArrayList<>();
        for (NavigationNode root : tree.getRootNodes()) {
            collect(root, result);
        }
        return result;
    }

    private static void collect(NavigationNode node, List<NavigationNode> result) {
        if (node.hasPage() && node.pageId() != null) {
            result.add(node);
        }
        for (NavigationNode child : node.children()) {
            collect(child, result);
        }
    }

    static List<NavigationNode> pathTo(NavigationTree tree, ResourceLocation pageId) {
        List<NavigationNode> path = new ArrayList<>();
        for (NavigationNode root : tree.getRootNodes()) {
            if (find(root, pageId, path)) {
                return path;
            }
        }
        return List.of();
    }

    private static boolean find(NavigationNode node, ResourceLocation pageId, List<NavigationNode> path) {
        path.add(node);
        if (pageId.equals(node.pageId())) {
            return true;
        }
        for (NavigationNode child : node.children()) {
            if (find(child, pageId, path)) {
                return true;
            }
        }
        path.removeLast();
        return false;
    }
}
