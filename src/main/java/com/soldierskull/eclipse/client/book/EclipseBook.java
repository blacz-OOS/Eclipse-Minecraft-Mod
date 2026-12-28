package com.soldierskull.eclipse.client.book;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

/**
 * Conteúdo de um livro no padrão do Eclipse (estilo grimório de capítulos): uma árvore de {@link Node}s.
 * A raiz mostra o texto de abertura na página esquerda e a lista de capítulos na direita; um nó com filhos é
 * uma CATEGORIA (lista as entradas dentro dela); um nó sem filhos é uma ENTRADA (páginas de texto e/ou
 * {@link CustomPage}s). A tela é {@link EclipseBookScreen}; cada livro do mod só monta esta árvore.
 */
public final class EclipseBook {

    /** Identificador do livro (separa o "já lido" de cada livro). */
    public final String id;
    /** Título exibido na página de abertura. */
    public final String title;
    /** Texto da página esquerda do índice (aceita códigos § e \n). */
    public final String landing;
    /** Ícone da aba lateral (volta ao índice). */
    public final ItemStack tabIcon;
    public final Node root;

    public EclipseBook(String id, String title, String landing, ItemStack tabIcon) {
        this.id = id;
        this.title = title;
        this.landing = landing;
        this.tabIcon = tabIcon;
        this.root = new Node(null, "root", title, ItemStack.EMPTY, true);
    }

    /** Parte do conteúdo de uma entrada. */
    static final class Part {
        static final int TEXT = 0, BLANK = 1, NEW_PAGE = 2, KEEP = 3, CUSTOM = 4;
        final int kind;
        String text;
        int color;
        int lines;
        CustomPage page;

        Part(int kind) {
            this.kind = kind;
        }
    }

    public static final class Node {
        final Node parent;
        public final String id;
        public final String name;
        public final ItemStack icon;
        final boolean category;
        /** Entrada bloqueada: aparece apagada e só mostra {@link #lockedText}. */
        public boolean locked;
        public String lockedText = "";
        /** Categoria: texto da página esquerda. */
        public String description = "";
        final List<Node> children = new ArrayList<>();
        final List<Part> parts = new ArrayList<>();
        CustomPage pinned;

        Node(Node parent, String id, String name, ItemStack icon, boolean category) {
            this.parent = parent;
            this.id = id;
            this.name = name;
            this.icon = icon;
            this.category = category;
        }

        public boolean isCategory() {
            return this.category;
        }

        public Node getParent() {
            return this.parent;
        }

        /** Caminho estavel ("cat/entrada") usado para lembrar o que ja foi lido. */
        public String path() {
            return this.parent == null ? this.id : this.parent.path() + "/" + this.id;
        }

        public Node category(String id, String name, ItemStack icon, String description) {
            Node node = new Node(this, id, name, icon, true);
            node.description = description == null ? "" : description;
            this.children.add(node);
            return node;
        }

        public Node entry(String id, String name, ItemStack icon) {
            Node node = new Node(this, id, name, icon, false);
            this.children.add(node);
            return node;
        }

        /** Texto com a cor padrão de tinta. */
        public Node text(String text) {
            return text(-1, text);
        }

        /** Texto com cor ARGB própria (use -1 para a tinta padrão). Códigos § continuam valendo. */
        public Node text(int color, String text) {
            Part p = new Part(Part.TEXT);
            p.text = text;
            p.color = color;
            this.parts.add(p);
            return this;
        }

        /** Linha em negrito colorida (subtítulo dentro da entrada). */
        public Node heading(int color, String text) {
            return text(color, "§l" + text);
        }

        public Node blank() {
            this.parts.add(new Part(Part.BLANK));
            return this;
        }

        public Node newPage() {
            this.parts.add(new Part(Part.NEW_PAGE));
            return this;
        }

        /** Se não restarem {@code lines} linhas na página atual, começa uma nova. */
        public Node keepTogether(int lines) {
            Part p = new Part(Part.KEEP);
            p.lines = lines;
            this.parts.add(p);
            return this;
        }

        /** Página própria (diagrama, entidade...) na ordem do texto. */
        public Node custom(CustomPage page) {
            Part p = new Part(Part.CUSTOM);
            p.page = page;
            this.parts.add(p);
            return this;
        }

        /** Página fixada à direita da primeira dupla (o texto flui pela esquerda). */
        public Node pin(CustomPage page) {
            this.pinned = page;
            return this;
        }

        public Node lock(String lockedText) {
            this.locked = true;
            this.lockedText = lockedText;
            return this;
        }

        /** Texto de todas as partes, para a busca. */
        String searchBlob() {
            StringBuilder sb = new StringBuilder();
            for (Part p : this.parts) {
                if (p.kind == Part.TEXT && p.text != null) {
                    sb.append(p.text).append(' ');
                }
            }
            return sb.toString();
        }
    }
}
