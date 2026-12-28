package com.soldierskull.eclipse.client.book;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Tela unica de livro do Eclipse, no padrao dos livros de guia (Patchouli/Enchanted):
 * duas paginas, indice com a lista de capitulos (icone + nome, categorias em italico, "!" vermelho nas
 * entradas ainda nao lidas, cadeado nas bloqueadas), setas de pagina e de volta, aba do livro no canto
 * superior direito (volta ao indice, mostra quantas entradas sao novas) e pesquisa: com um indice aberto,
 * e so digitar. O conteudo vem de um {@link EclipseBook}; textura em textures/gui/eclipse_book.png (512x256).
 */
@OnlyIn(Dist.CLIENT)
public class EclipseBookScreen extends Screen {

    public static final ResourceLocation TEXTURE = new ResourceLocation("eclipse", "textures/gui/eclipse_book.png");
    private static final int TEX_W = 512;
    private static final int TEX_H = 256;

    public static final int BOOK_W = 272;
    public static final int BOOK_H = 180;
    /** Area util de uma pagina (para {@link CustomPage}). */
    public static final int PAGE_W = 108;
    public static final int PAGE_H = 142;

    private static final int LEFT_X = 16;
    private static final int RIGHT_X = 148;
    private static final int PAGE_Y = 16;
    private static final int LINE_H = 10;
    private static final int TITLE_BLOCK = 20;
    private static final int ROW_H = 11;

    public static final int INK = 0xFF3A2A18;
    public static final int TITLE = 0xFF3A1A5E;
    public static final int DIM = 0xFF8A7E68;
    private static final int HOVER = 0xFF7A2AB0;

    // sprites da textura (u, v, largura, altura)
    private static final int[] PREV = {0, 184}, PREV_HOVER = {20, 184};
    private static final int[] NEXT = {40, 184}, NEXT_HOVER = {60, 184};
    private static final int[] BACK = {80, 184}, BACK_HOVER = {100, 184};

    private final EclipseBook book;
    private int spread;
    private final Deque<Object[]> history = new ArrayDeque<>();
    private String query = "";
    private List<Page> pages = new ArrayList<>();
    private int bx;
    private int by;

    private static final class Line {
        final IReorderingProcessor text;
        final int color;

        Line(IReorderingProcessor text, int color) {
            this.text = text;
            this.color = color;
        }
    }

    private static final class Page {
        String title;
        final List<Line> lines = new ArrayList<>();
        CustomPage custom;
        List<EclipseBook.Node> rows;

        int capacity() {
            return (PAGE_H - (this.title != null ? TITLE_BLOCK : 0)) / LINE_H;
        }
    }

    public EclipseBookScreen(EclipseBook book) {
        super(new StringTextComponent(book.title));
        this.book = book;
    }

    // ------------------------------------------------------------------ estado

    private EclipseBook.Node currentNode;

    @Override
    protected void init() {
        super.init();
        this.bx = (this.width - BOOK_W) / 2;
        this.by = (this.height - BOOK_H) / 2;
        if (this.currentNode == null) {
            this.currentNode = this.book.root;
        }
        rebuild();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void open(EclipseBook.Node node) {
        this.history.push(new Object[] {this.currentNode, this.spread});
        this.currentNode = node;
        this.spread = 0;
        this.query = "";
        if (!node.isCategory() && !node.locked) {
            BookProgress.markRead(this.book.id, node.path());
        }
        flip();
        rebuild();
    }

    private void goBack() {
        if (!this.query.isEmpty()) {
            this.query = "";
            this.spread = 0;
            rebuild();
            return;
        }
        if (!this.history.isEmpty()) {
            Object[] state = this.history.pop();
            this.currentNode = (EclipseBook.Node) state[0];
            this.spread = (Integer) state[1];
            flip();
            rebuild();
        } else if (this.currentNode != this.book.root) {
            home();
        }
    }

    private void home() {
        this.history.clear();
        this.currentNode = this.book.root;
        this.spread = 0;
        this.query = "";
        flip();
        rebuild();
    }

    private boolean canGoBack() {
        return !this.query.isEmpty() || !this.history.isEmpty() || this.currentNode != this.book.root;
    }

    private int spreadCount() {
        return Math.max(1, (this.pages.size() + 1) / 2);
    }

    private void turn(int delta) {
        int next = Math.max(0, Math.min(spreadCount() - 1, this.spread + delta));
        if (next != this.spread) {
            this.spread = next;
            flip();
        }
    }

    private static void flip() {
        Minecraft.getInstance().getSoundManager().play(SimpleSound.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    // ------------------------------------------------------------------ paginas

    private void rebuild() {
        this.pages = new ArrayList<>();
        EclipseBook.Node node = this.currentNode;
        if (!this.query.isEmpty()) {
            buildSearch();
        } else if (node.isCategory()) {
            buildIndex(node);
        } else {
            buildEntry(node);
        }
        this.spread = Math.max(0, Math.min(this.spread, spreadCount() - 1));
    }

    private static String tr(String key, Object... args) {
        return new TranslationTextComponent(key, args).getString();
    }

    private void addText(Page page, int color, String text) {
        for (IReorderingProcessor line : this.font.split(new StringTextComponent(text), PAGE_W)) {
            page.lines.add(new Line(line, color));
        }
    }

    private void buildIndex(EclipseBook.Node node) {
        boolean root = node == this.book.root;
        Page intro = new Page();
        intro.title = root ? this.book.title : node.name;
        addText(intro, INK, root ? this.book.landing : node.description);
        // dica de pesquisa no pe da pagina
        int free = intro.capacity() - intro.lines.size();
        if (free >= 3) {
            while (intro.lines.size() < intro.capacity() - 2) {
                intro.lines.add(new Line(IReorderingProcessor.EMPTY, INK));
            }
            addText(intro, DIM, tr("book.eclipse.search.hint"));
        }
        clamp(intro);
        this.pages.add(intro);
        addRows(node.children, tr("book.eclipse.chapters"));
    }

    private void addRows(List<EclipseBook.Node> all, String firstTitle) {
        int firstCap = (PAGE_H - TITLE_BLOCK) / ROW_H;
        int restCap = PAGE_H / ROW_H;
        int i = 0;
        boolean first = true;
        do {
            int cap = first ? firstCap : restCap;
            Page p = new Page();
            p.title = first ? firstTitle : null;
            p.rows = new ArrayList<>(all.subList(i, Math.min(all.size(), i + cap)));
            this.pages.add(p);
            i += cap;
            first = false;
        } while (i < all.size());
    }

    private void buildSearch() {
        String q = this.query.toLowerCase(Locale.ROOT);
        List<EclipseBook.Node> hits = new ArrayList<>();
        collect(this.book.root, q, hits);
        Page intro = new Page();
        intro.title = tr("book.eclipse.search.title");
        addText(intro, TITLE, "§l\"" + this.query + "\"§r_");
        intro.lines.add(new Line(IReorderingProcessor.EMPTY, INK));
        addText(intro, INK, hits.isEmpty() ? tr("book.eclipse.search.none") : tr("book.eclipse.search.count", hits.size()));
        addText(intro, DIM, "");
        addText(intro, DIM, tr("book.eclipse.search.clear"));
        clamp(intro);
        this.pages.add(intro);
        addRows(hits, tr("book.eclipse.chapters"));
    }

    private static void collect(EclipseBook.Node node, String q, List<EclipseBook.Node> out) {
        for (EclipseBook.Node child : node.children) {
            boolean match = child.name.toLowerCase(Locale.ROOT).contains(q)
                    || (!child.locked && child.searchBlob().toLowerCase(Locale.ROOT).contains(q));
            if (match && !child.isCategory()) {
                out.add(child);
            }
            if (child.isCategory()) {
                if (match) {
                    out.add(child);
                }
                collect(child, q, out);
            }
        }
    }

    private void buildEntry(EclipseBook.Node node) {
        List<Page> seq = new ArrayList<>();
        Page cur = new Page();
        cur.title = node.name;
        seq.add(cur);
        if (node.locked) {
            addText(cur, DIM, node.lockedText);
        } else {
            for (EclipseBook.Part part : node.parts) {
                switch (part.kind) {
                    case EclipseBook.Part.NEW_PAGE:
                        if (!cur.lines.isEmpty()) {
                            cur = nextText(seq);
                        }
                        break;
                    case EclipseBook.Part.BLANK:
                        if (!cur.lines.isEmpty() && cur.lines.size() < cur.capacity()) {
                            cur.lines.add(new Line(IReorderingProcessor.EMPTY, INK));
                        }
                        break;
                    case EclipseBook.Part.KEEP:
                        if (!cur.lines.isEmpty() && cur.capacity() - cur.lines.size() < part.lines) {
                            cur = nextText(seq);
                        }
                        break;
                    case EclipseBook.Part.CUSTOM:
                        Page custom = new Page();
                        custom.custom = part.page;
                        seq.add(custom);
                        cur = nextText(seq);
                        break;
                    default:
                        int color = part.color == -1 ? INK : part.color;
                        for (IReorderingProcessor line : this.font.split(new StringTextComponent(part.text), PAGE_W)) {
                            if (cur.lines.size() >= cur.capacity()) {
                                cur = nextText(seq);
                            }
                            cur.lines.add(new Line(line, color));
                        }
                }
            }
        }
        // remove paginas de texto vazias criadas no fim (exceto a primeira, que leva o titulo)
        for (int i = seq.size() - 1; i > 0; i--) {
            Page p = seq.get(i);
            if (p.custom == null && p.lines.isEmpty() && p.rows == null) {
                seq.remove(i);
            } else {
                break;
            }
        }
        if (node.pinned != null && !node.locked) {
            Page pinned = new Page();
            pinned.custom = node.pinned;
            seq.add(Math.min(1, seq.size()), pinned);
        }
        this.pages.addAll(seq);
    }

    /** Nenhum texto passa do fim da pagina: o que nao cabe e cortado (o conteudo longo vai em entradas, que fluem). */
    private static void clamp(Page page) {
        while (page.lines.size() > page.capacity()) {
            page.lines.remove(page.lines.size() - 1);
        }
    }

    private static Page nextText(List<Page> seq) {
        Page p = new Page();
        seq.add(p);
        return p;
    }

    // ------------------------------------------------------------------ desenho

    private void blitSprite(MatrixStack ms, int x, int y, int[] uv, int w, int h) {
        this.minecraft.getTextureManager().bind(TEXTURE);
        AbstractGui.blit(ms, x, y, w, h, (float) uv[0], (float) uv[1], w, h, TEX_W, TEX_H);
    }

    private int unreadCount(EclipseBook.Node node) {
        int n = 0;
        for (EclipseBook.Node child : node.children) {
            if (child.isCategory()) {
                n += unreadCount(child);
            } else if (!child.locked && !BookProgress.isRead(this.book.id, child.path())) {
                n++;
            }
        }
        return n;
    }

    private Page page(int index) {
        return index >= 0 && index < this.pages.size() ? this.pages.get(index) : null;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(ms);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // aba (atras do livro)
        int tabX = this.bx + BOOK_W - 8;
        int tabY = this.by + 14;
        this.minecraft.getTextureManager().bind(TEXTURE);
        AbstractGui.blit(ms, tabX, tabY, 24, 22, 122.0F, 184.0F, 24, 22, TEX_W, TEX_H);
        // livro
        this.minecraft.getTextureManager().bind(TEXTURE);
        AbstractGui.blit(ms, this.bx, this.by, BOOK_W, BOOK_H, 0.0F, 0.0F, BOOK_W, BOOK_H, TEX_W, TEX_H);
        // icone da aba + contagem de novas
        ItemStack tabIcon = this.book.tabIcon;
        if (!tabIcon.isEmpty()) {
            drawIcon(tabIcon, this.bx + BOOK_W + 1, tabY + 5, 0.75F);
        }
        int unread = unreadCount(this.book.root);
        if (unread > 0) {
            String n = String.valueOf(unread);
            ms.pushPose();
            ms.translate(this.bx + BOOK_W + 13 - this.font.width(n) * 0.5F, tabY + 15, 300);
            ms.scale(0.5F, 0.5F, 1.0F);
            this.font.drawShadow(ms, n, 0, 0, 0xFFFFFFFF);
            ms.popPose();
        }

        Page left = page(this.spread * 2);
        Page right = page(this.spread * 2 + 1);
        if (left != null) {
            renderPage(ms, left, this.bx + LEFT_X, this.by + PAGE_Y, mouseX, mouseY, partialTicks);
        }
        if (right != null) {
            renderPage(ms, right, this.bx + RIGHT_X, this.by + PAGE_Y, mouseX, mouseY, partialTicks);
        }

        // setas
        int arrowY = this.by + BOOK_H - 6;
        if (this.spread > 0) {
            boolean hover = inside(mouseX, mouseY, this.bx + 20, arrowY, 18, 11);
            blitSprite(ms, this.bx + 20, arrowY, hover ? PREV_HOVER : PREV, 18, 11);
        }
        if (this.spread < spreadCount() - 1) {
            boolean hover = inside(mouseX, mouseY, this.bx + BOOK_W - 38, arrowY, 18, 11);
            blitSprite(ms, this.bx + BOOK_W - 38, arrowY, hover ? NEXT_HOVER : NEXT, 18, 11);
        }
        if (canGoBack()) {
            int backX = this.bx + BOOK_W / 2 - 9;
            boolean hover = inside(mouseX, mouseY, backX, arrowY, 18, 11);
            blitSprite(ms, backX, arrowY, hover ? BACK_HOVER : BACK, 18, 11);
        }
        RenderSystem.disableBlend();
        super.render(ms, mouseX, mouseY, partialTicks);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void drawIcon(ItemStack stack, int x, int y, float scale) {
        RenderSystem.pushMatrix();
        RenderSystem.translatef(x, y, 0.0F);
        RenderSystem.scalef(scale, scale, 1.0F);
        this.itemRenderer.renderGuiItem(stack, 0, 0);
        RenderSystem.popMatrix();
    }

    private void drawFit(MatrixStack ms, String text, int cx, int y, int color) {
        int w = this.font.width(text);
        float scale = w > PAGE_W ? (float) PAGE_W / w : 1.0F;
        ms.pushPose();
        ms.translate(cx, y, 0);
        ms.scale(scale, scale, 1.0F);
        this.font.draw(ms, text, -w / 2.0F, 0, TITLE);
        ms.popPose();
    }

    private void renderPage(MatrixStack ms, Page page, int px, int py, int mouseX, int mouseY, float pt) {
        int y = py;
        if (page.title != null) {
            drawFit(ms, "§l" + page.title, px + PAGE_W / 2, py + 1, TITLE);
            this.minecraft.getTextureManager().bind(TEXTURE);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            AbstractGui.blit(ms, px + (PAGE_W - 90) / 2, py + 11, 90, 7, 0.0F, 198.0F, 90, 7, TEX_W, TEX_H);
            y = py + TITLE_BLOCK;
        }
        if (page.custom != null) {
            page.custom.render(ms, this, px, py, mouseX, mouseY, 0.0F);
            return;
        }
        if (page.rows != null) {
            for (int i = 0; i < page.rows.size(); i++) {
                renderRow(ms, page.rows.get(i), px, y + i * ROW_H, mouseX, mouseY);
            }
            return;
        }
        for (Line line : page.lines) {
            if (line.text != IReorderingProcessor.EMPTY) {
                this.font.draw(ms, line.text, px, y, line.color);
            }
            y += LINE_H;
        }
    }

    private void renderRow(MatrixStack ms, EclipseBook.Node node, int px, int ry, int mouseX, int mouseY) {
        boolean hover = inside(mouseX, mouseY, px, ry, PAGE_W, ROW_H);
        if (!node.icon.isEmpty()) {
            drawIcon(node.icon, px, ry + 1, 0.5F);
        }
        String name = node.name;
        int color = node.locked ? DIM : (hover ? HOVER : INK);
        String shown = (node.isCategory() ? "§o" : "") + name;
        int maxW = PAGE_W - 11 - 11;
        // nome longo: reduz a fonte (ate 62%) antes de cortar com "..."
        float scale = 1.0F;
        int textW = this.font.width(shown);
        if (textW > maxW) {
            scale = Math.max(0.62F, (float) maxW / textW);
        }
        if (this.font.width(shown) * scale > maxW) {
            shown = (node.isCategory() ? "§o" : "")
                    + this.font.plainSubstrByWidth(name, (int) (maxW / scale) - this.font.width("...")) + "...";
        }
        ms.pushPose();
        ms.translate(px + 11, ry + 2 + (1.0F - scale) * 4.0F, 0);
        ms.scale(scale, scale, 1.0F);
        this.font.draw(ms, shown, 0, 0, color);
        ms.popPose();
        if (node.locked) {
            blitSprite(ms, px + PAGE_W - 8, ry + 1, new int[] {162, 184}, 7, 9);
        } else if (node.isCategory() ? unreadCount(node) > 0 : !BookProgress.isRead(this.book.id, node.path())) {
            blitSprite(ms, px + PAGE_W - 10, ry + 1, new int[] {150, 184}, 9, 9);
        }
    }

    // ------------------------------------------------------------------ entrada

    private EclipseBook.Node rowAt(Page page, int px, int py, double mx, double my) {
        if (page == null || page.rows == null) {
            return null;
        }
        int y0 = py + (page.title != null ? TITLE_BLOCK : 0);
        for (int i = 0; i < page.rows.size(); i++) {
            if (inside(mx, my, px, y0 + i * ROW_H, PAGE_W, ROW_H)) {
                return page.rows.get(i);
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 1) {
            goBack();
            return true;
        }
        if (button == 0) {
            int arrowY = this.by + BOOK_H - 6;
            if (this.spread > 0 && inside(mx, my, this.bx + 20, arrowY, 18, 11)) {
                turn(-1);
                return true;
            }
            if (this.spread < spreadCount() - 1 && inside(mx, my, this.bx + BOOK_W - 38, arrowY, 18, 11)) {
                turn(1);
                return true;
            }
            if (canGoBack() && inside(mx, my, this.bx + BOOK_W / 2 - 9, arrowY, 18, 11)) {
                goBack();
                return true;
            }
            if (inside(mx, my, this.bx + BOOK_W, this.by + 14, 16, 22)) {
                home();
                return true;
            }
            EclipseBook.Node hit = rowAt(page(this.spread * 2), this.bx + LEFT_X, this.by + PAGE_Y, mx, my);
            if (hit == null) {
                hit = rowAt(page(this.spread * 2 + 1), this.bx + RIGHT_X, this.by + PAGE_Y, mx, my);
            }
            if (hit != null) {
                open(hit);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        turn(delta > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256 && !this.query.isEmpty()) { // ESC limpa a pesquisa
            this.query = "";
            this.spread = 0;
            rebuild();
            return true;
        }
        if (key == 263 || key == 266) { // esquerda / page up
            turn(-1);
            return true;
        }
        if (key == 262 || key == 267) { // direita / page down
            turn(1);
            return true;
        }
        if (key == 259) { // backspace
            if (!this.query.isEmpty()) {
                this.query = this.query.substring(0, this.query.length() - 1);
                this.spread = 0;
                rebuild();
            } else {
                goBack();
            }
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        EclipseBook.Node node = this.currentNode;
        if ((node.isCategory() || !this.query.isEmpty()) && c >= 32 && c != 127 && this.query.length() < 24) {
            this.query += c;
            this.spread = 0;
            rebuild();
            return true;
        }
        return super.charTyped(c, mods);
    }

    /** Abre o livro. */
    public static void open(EclipseBook book) {
        Minecraft.getInstance().setScreen(new EclipseBookScreen(book));
    }
}
