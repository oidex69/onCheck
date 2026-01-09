package com.example.oncheck.Controller;

import java.net.URL;
import java.util.ResourceBundle;

import com.example.oncheck.App;
import com.example.oncheck.LinkedNode;
import com.example.oncheck.database.databaseAction;
import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class loginController implements Initializable {

    @FXML
    Label datePicker, errorMessage, errorMessage1, createAccountLabel, logIn;

    @FXML
    TextField createUsrname;


    @FXML
    VBox login, createAccount;

    @FXML
    ComboBox<String> accountType;

    @FXML
    TextField userNameField;

    @FXML
    PasswordField passwordField,createPassword, checkPassword;  // Change to PasswordField for password input

    @FXML
    Button loginButton, createButton;

    LinkedNode link;
    databaseAction action;

    public void goMain(ActionEvent event){
        try {
            App.changeScene("Main3.0.fxml",null,null,false,false);
        } catch (Exception e) {

        }
    }

    public void print() {
        LinkedNode.setUserName("admin");
        LinkedNode.setacctLoginStat(true);
        // LinkedNode.setuserLoginStat(true);
    }

    @SuppressWarnings("unused")
    private void checkAccount(ActionEvent event) {
        action = new databaseAction();
        String username = userNameField.getText().trim();
        String password = passwordField.getText().trim();

        userNameField.setOnMouseClicked(event2 ->{
            if(errorMessage.isVisible()){
                errorMessage.setVisible(false);
            }
        });

        passwordField.setOnMouseClicked(event2 ->{
            if(errorMessage.isVisible()){
                errorMessage.setVisible(false);
            }
        });

        if (username.isEmpty()) {
            errorMessage.setVisible(true);
            errorMessage.setText("Username is empty.");
            return;
        }else if(password.isEmpty()){
            errorMessage.setVisible(true);
            errorMessage.setText("Password is empty.");
            return;
        }

        LinkedNode.setacctLoginStat(action.readAccountant(username, password));

        if (LinkedNode.getAcctLoginStat()) {
            LinkedNode.setUserName(username);
            goMain(event);
        } else {
            LinkedNode.setuserLoginStat(action.readUser(username, password));
            if (LinkedNode.getUserLoginStat()) {
                LinkedNode.setUserName(username);
                goMain(event);
            } else {
                errorMessage.setVisible(true);
                errorMessage.setText("The credentials are invalid!");
            }
        }
    }

    private void createAccount(ActionEvent event) {

        action = new databaseAction();
        String createPass = createPassword.getText().trim();
        String checkPass = checkPassword.getText().trim();
        String acct = accountType.getValue();

        if(!createPass.isEmpty() && !checkPass.isEmpty() && acct!=null){
            if(createPass.equals(checkPass)){
                if(action.createUser(createUsrname.getText().trim(),createPass ,accountType.getValue())){
                    switchToLogin();
                }else{
                    errorMessage1.setVisible(true);
                    errorMessage1.setText("Password doesnot Match with Each other");
                }
            }
        }else{
            errorMessage1.setVisible(true);
            errorMessage1.setText("Please Fill all the form");
        }
    }

    private void clearErrorMessage() {
        if (errorMessage1.isVisible()) {
            errorMessage1.setVisible(false);
        }
        if(errorMessage.isVisible()){
            errorMessage1.setVisible(false);
        }
    }

    @SuppressWarnings("unused")
    private void transitionEffect(VBox fadeout,VBox fadin){
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.2));
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.2));
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        fadeOut.setNode(fadeout);
        fadeOut.setOnFinished(e -> {
            fadeout.setVisible(false);
            fadin.setVisible(true);
            fadeIn.setNode(fadin);
            fadeIn.play();
        });
        fadeOut.play();
    }

    @SuppressWarnings("unused")
    private void switchToCreateAccount() {
        transitionEffect(login,createAccount);

        errorMessage1.setVisible(false);
        checkPassword.clear();
        accountType.getItems().clear();
        accountType.getItems().addAll("Accountant", "User");
        createPassword.clear();
        createUsrname.clear();

        checkPassword.setDisable(true);

        createPassword.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.trim().isEmpty() || newValue.length() < 8) {
                checkPassword.setDisable(true);
            } else {
                checkPassword.clear();
                checkPassword.setDisable(false);
            }
        });

        // Validate username to allow only alphabetic characters and spaces
        createUsrname.addEventFilter(KeyEvent.KEY_TYPED, event1 -> {
            String character = event1.getCharacter();
            if (!character.matches("[a-zA-Z ]")) {
                event1.consume();  // Prevent the non-alphabetical character from being typed
            }

        });

        accountType.setOnMouseClicked(event2 -> clearErrorMessage());
        createUsrname.setOnMouseClicked(event2 -> clearErrorMessage());
        createPassword.setOnMouseClicked(event2 -> clearErrorMessage());
        checkPassword.setOnMouseClicked(event2 -> clearErrorMessage());

    }

    @SuppressWarnings("unused")
    private void switchToLogin() {
        errorMessage.setVisible(false);
        userNameField.clear();
        passwordField.clear();
        transitionEffect(createAccount,login);

        passwordField.setOnMouseClicked(event2 -> clearErrorMessage());
        userNameField.setOnMouseClicked(event2 -> clearErrorMessage());
    }

    @SuppressWarnings("unused")
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        link = new LinkedNode();
        datePicker.setText(link.getDateString());

        switchToLogin();

        createAccountLabel.setOnMouseClicked(event -> switchToCreateAccount());
        logIn.setOnMouseClicked(event -> switchToLogin());
        loginButton.setOnAction(this::checkAccount);
        createButton.setOnAction(this::createAccount);
    }

}
