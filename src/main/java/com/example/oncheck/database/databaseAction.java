package com.example.oncheck.database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

// import java.time.LocalDate;

import com.example.oncheck.LinkedNode;

public class databaseAction {

    public int count(){
        String query ="SELECT COUNT(*) FROM datacollection";

        try(Connection connection = databaseConnection.getConnection();
            Statement statement = connection.createStatement();
            ResultSet rstSet = statement.executeQuery(query)){
            if(rstSet.next()){
                int index = rstSet.getInt(1);
                return index;
            }
        }catch(Exception e){

        }
        return 0;
    }

    public int countWithDate(LocalDate date){
        String query ="SELECT COUNT(*) FROM datacollection WHERE entDate = ?";
        try(Connection connection = databaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)){
            statement.setDate(1, Date.valueOf(date));
            try(ResultSet rstSet = statement.executeQuery()) {
                if(rstSet.next()) {
                    int index =rstSet.getInt(1);
                    return index;
                }
            }
        }catch(Exception e){

        }
        return 0;
    }

    public void save(int index,LinkedNode node){
        // String[] name = {"hello","world","1","2","#"}; //example for hellotry database

        String query = "INSERT INTO datacollection (entDate,debit,credit,descp,amount) VALUES (?,?,?,?,?)";

        try (Connection connection = databaseConnection.getConnection(); // Call the method from databaseConnection class
             PreparedStatement preparedStatement = connection.prepareStatement(query)){
            for (int i=0;i < index ;i++) {
                // Ensure the arrays have values at this index
                preparedStatement.setDate(1,Date.valueOf(node.getDate()));
                preparedStatement.setString(2, node.debit[i]);
                preparedStatement.setString(3, node.credit[i]);
                preparedStatement.setString(4, node.descp[i]);
                preparedStatement.setDouble(5, node.amount[i]);

                preparedStatement.addBatch();  // Add to batch
            }

            int[] rowsInserted = preparedStatement.executeBatch();
            if (rowsInserted.length > 0) {
                // System.out.println("A new user was inserted successfully!");
            }

        } catch (SQLException exception) {
            System.out.println("Error inserting user: " + exception.getMessage());
            exception.printStackTrace();
        }
    }

    public LinkedNode read(int dataIndex,LocalDate date) {
        int i = 0;

        LinkedNode node = new LinkedNode();
        node.initialize(dataIndex); // Initialize node arrays to hold dataCount items

        String sql = "SELECT * FROM datacollection WHERE entDate = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Set the date parameter in the query
            statement.setDate(1, Date.valueOf(date));

            try (ResultSet result = statement.executeQuery()) {
                // Use while loop to iterate over ResultSet rows
                while (result.next() && i < dataIndex) {
                    node.addDebit(i, result.getString("debit"));
                    node.addCredit(i, result.getString("credit"));
                    node.adddesc(i, result.getString("descp"));
                    node.addamount(i, result.getDouble("amount"));
                    i++;
                }
                // node.printAll(i);  // Print all retrieved data for debugging purposes
            }
        } catch (Exception e) {
            e.printStackTrace(); // Log exception details for debugging
        }
        return node;
    }

    public boolean readAccountant(String username, String password) {
        String sql = "SELECT acct_password FROM accountant WHERE acct_userName = ? AND acct_password = ?";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean readUser(String username,String password){
        String sql = "SELECT user_password FROM viewer WHERE user_userName ="+"'"+username+"'";

        try (Connection connection = databaseConnection.getConnection();
             Statement statement = connection.prepareStatement(sql)) {

            try (ResultSet result = statement.executeQuery(sql)) {
                // Use while loop to iterate over ResultSet rows
                if(result.next() && password.equals(result.getString("user_password"))) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); // Log exception details for debugging
        }
        return false;
    }

    public boolean createUser(String username, String password, String userType) {
        String query = null;

        // Determine the appropriate query based on userType
        if ("Accountant".equals(userType)) {
            query = "INSERT INTO accountant (acct_userName, acct_password) VALUES (?, ?)";
        } else if ("User".equals(userType)) {
            query = "INSERT INTO viewer (user_userName, user_password) VALUES (?, ?)";
        } else {
            System.out.println("Invalid user type!");
            return false;
        }

        // Use PreparedStatement for parameterized query
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            // Set query parameters
            statement.setString(1, username);
            statement.setString(2, password);

            // Execute the query
            int rowsInserted = statement.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println(rowsInserted);
                System.out.println("A new user was inserted successfully!");
                return true;
            }

        } catch (SQLException e) {
            // Log the exception for debugging
            e.printStackTrace();
        }
        return false;
    }

    public void printAll(int index,LinkedNode node) {
        double total=0;
        System.out.printf("%-15s %-15s %-15s %15s%n", "Debit", "Credit", "Description", "Amount");
        for(int i=0;i < index ;i++){
            if(node.credit[i] != null){
                System.out.printf("%-15s %-15s %-15s %15.2f%n", node.debit[i], node.credit[i], node.descp[i], node.amount[i]);
                total+=node.amount[i];
            }else{
                break;
            }
        }
        System.out.println("Total amount = "+total);
    }

    public static void main(String[] args) {
        // databaseAction obj = new databaseAction();
        // LinkedNode node = new LinkedNode();
        // obj.read(node);
    }
}

