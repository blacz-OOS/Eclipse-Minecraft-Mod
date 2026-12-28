package com.soldierskull.eclipse.client.book;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Página com desenho próprio dentro de um livro (diagrama de círculo, entidade, imagem...). */
public interface CustomPage {

    /**
     * @param x,y   canto superior esquerdo da área útil da página (em pixels da tela)
     * @param width área útil: {@link EclipseBookScreen#PAGE_W} x {@link EclipseBookScreen#PAGE_H}
     */
    void render(MatrixStack matrices, EclipseBookScreen screen, int x, int y, int mouseX, int mouseY, float partialTicks);
}
