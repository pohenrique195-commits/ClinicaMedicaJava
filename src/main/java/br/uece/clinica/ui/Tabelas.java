package br.uece.clinica.ui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;
import java.util.function.Function;

final class Tabelas {
    private static final double ALTURA_LINHA = 44;

    private Tabelas() {}

    static <T> TableColumn<T, String> coluna(String titulo, Function<T, String> texto, double largura) {
        TableColumn<T, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(cd -> new ReadOnlyStringWrapper(texto.apply(cd.getValue())));
        col.setPrefWidth(largura);
        col.setSortable(false);
        return col;
    }

    static <T> TableColumn<T, String> colunaStatus(String titulo, Function<T, String> texto,
                                                   String prefixoCss, double largura) {
        TableColumn<T, String> col = coluna(titulo, texto, largura);
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String valor, boolean vazio) {
                super.updateItem(valor, vazio);
                getStyleClass().removeIf(s -> s.startsWith("estado-") || s.equals("pendente") || s.equals("paga"));
                if (vazio || valor == null) {
                    setText(null);
                    return;
                }
                setText(valor);
                getStyleClass().add(prefixoCss + valor.toLowerCase());
            }
        });
        return col;
    }

    static <T> TableColumn<T, Void> colunaAcao(String titulo, Function<T, Node> fabrica, double largura) {
        TableColumn<T, Void> col = new TableColumn<>(titulo);
        col.setPrefWidth(largura);
        col.setSortable(false);
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Void v, boolean vazio) {
                super.updateItem(v, vazio);
                if (vazio || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }
                setGraphic(fabrica.apply(getTableView().getItems().get(getIndex())));
            }
        });
        return col;
    }

    static void ajustarAltura(TableView<?> t, int linhas, String textoVazio) {
        t.setPlaceholder(new Label(textoVazio));
        t.setFixedCellSize(ALTURA_LINHA);
        double h = Math.max(linhas, 1) * ALTURA_LINHA + 36;
        t.setPrefHeight(h);
        t.setMinHeight(h);
        t.setMaxHeight(h);
        List<? extends TableColumn<?, ?>> colunas = t.getColumns();
        double fixas = 0;
        for (int i = 0; i < colunas.size() - 1; i++) fixas += colunas.get(i).getPrefWidth();
        colunas.get(colunas.size() - 1).prefWidthProperty().bind(t.widthProperty().subtract(fixas + 20));
    }
}
