package com.kinly.client;

import com.kinly.client.api.ApiClient;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

public class HelloController {
    @FXML
    private Label welcomeText;
    private ApiClient apiClient = new ApiClient();

    @FXML
    protected void onHelloButtonClick() throws IOException, InterruptedException {
        welcomeText.setText(apiClient.getHealth());
    }
}
