package controller;

import entities.Service;
import entities.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Pagination;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import services.ServiceService;

import java.io.IOException;
import java.util.List;

public class homeFrontanController {

    @FXML
    private Pagination pag;
    private User currentUser;
    private final int itemsPerPage = 3;
    private List<Service> services;

    @FXML
    public void initialize() {
        ServiceService ss = new ServiceService();
        services = ss.readAll();

        int pageCount = (int) Math.ceil((double) services.size() / itemsPerPage);
        pag.setPageCount(pageCount);
        pag.setCurrentPageIndex(0);
        pag.setPageFactory(this::createPage);
        System.out.println(currentUser);
    }

    private VBox createPage(int pageIndex) {
        GridPane grid = new GridPane();
        grid.setHgap(40);
        grid.setVgap(30);
        grid.setStyle("-fx-alignment: center;");

        int column = 0;

        int start = pageIndex * itemsPerPage;
        int end = Math.min(start + itemsPerPage, services.size());

        try {
            for (int i = start; i < end; i++) {
                Service s = services.get(i);
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/card.fxml"));
                VBox card = fxmlLoader.load();
                card.getStyleClass().add("form-card");

                CardController cc = fxmlLoader.getController();
                cc.setData(s);

                grid.add(card, column++, 0);
                GridPane.setMargin(card, new Insets(10));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        VBox container = new VBox(grid);
        container.setStyle("-fx-alignment: center;");
        return container;
    }

    public void setUser(User user) {
        this.currentUser = user;
    }
}
