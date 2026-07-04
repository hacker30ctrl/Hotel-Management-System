package HotelReservationSystem;

import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HotelReservationSystem {
    private static  final String url="jdbc:mysql://localhost:3306/hotel";
    private static final String username="root";
    private static final String password="Ashwin@6307";
    static void main() {

        try{
            Class.forName("com.mysql.jdbc.Driver");
        }catch(ClassNotFoundException e){
            e.printStackTrace();
        }

        try{
            Connection connection=DriverManager.getConnection(url,username,password);
            Scanner scanner= new Scanner(System.in);
            while(true){

                System.out.println("Welcome to Hotel Reservation System!!!!!");
                System.out.println("1. Reserve a Room:");
                System.out.println("2. View Reservation:");
                System.out.println("3. get Room Number:");
                System.out.println("4. Update Reservation:");
                System.out.println("5. Delete Reservation:");
                System.out.println("6. Exit");
                System.out.println("Choose an option: ");
int choice=scanner.nextInt();
scanner.nextLine();
switch (choice){
    case 1: reserveRoom(connection,scanner);
    break;
    case 2:
        viewReservation(connection);
        break;
    case 3:
        getRoomNumber(connection,scanner);
        break;
    case 4:
        updateReservation(connection,scanner);
        break;
    case 5:
        deleteReservation(connection,scanner);
        break;
    case 6:
        exit();
    default:
        System.out.println("Enter valid option");

}
            }
        }catch(SQLException | InterruptedException e) {
            e.printStackTrace();
        }

    }

    private static  void reserveRoom(Connection connection,Scanner scanner){


        System.out.println("Enter guest name:");
        String guestName=scanner.nextLine();
        System.out.println("Enter room number:");
        int roomNumber= scanner.nextInt();
        System.out.println("Enter contact number");
        String contactNumber=scanner.next();
        try{


            String sql="insert into reservation (guest_name,room_number,contact_number) values(?,?,?)";
            PreparedStatement preparedStatement= connection.prepareStatement(sql);
            preparedStatement.setString(1,guestName);
            preparedStatement.setInt(2,roomNumber);
            preparedStatement.setString(3,contactNumber);
            int affectedRows=preparedStatement.executeUpdate();
            if(affectedRows>0){
                System.out.println("Reservation Successful!!");

            }else{
                System.out.println("Reservation Failed!!");

            }
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    private static void viewReservation(Connection connection){
  String sql="select * from reservation;";
  try{
      PreparedStatement preparedStatement=connection.prepareStatement(sql);
      ResultSet resultSet=preparedStatement.executeQuery();
      System.out.println("Current Reservation:");
      System.out.println("+----------------+-----------------+-------------------------+-----------------------+-------------------+");
      System.out.println("| Reservation ID | Guest           | Room Number             | Contact Number        | Reservation Date  |");
      System.out.println("+----------------+-----------------+-------------------------+-----------------------+-------------------+");
while(resultSet.next()){
    int reservationId=resultSet.getInt("reservation_id");
    String guestName=resultSet.getString("guest_name");
    int roomNumber=resultSet.getInt("room_number");
    String contactNumber=resultSet.getString("contact_number");
    String reservationDate=resultSet.getTimestamp("resrevation_date").toString();

    System.out.printf("|%-16d|%-16s |%-25d|%-22s |%-7s |\n", reservationId , guestName , roomNumber ,contactNumber,reservationDate);
    System.out.println("+----------------+-----------------+-------------------------+-----------------------+-------------------+");
}
  }catch (SQLException e){
      e.printStackTrace();
  }
    }

    private static void getRoomNumber(Connection connection,Scanner scanner){
        try{
            System.out.println("Enter the reservation ID: ");
            int reservationID=scanner.nextInt();
            System.out.println("Enter Guest Name: ");
            String guestName=scanner.nextLine();
            String sql="select room_number from reservation where resrevation_id=? and guest_name=?;";
            PreparedStatement preparedStatement=connection.prepareStatement(sql);
            ResultSet resultSet=preparedStatement.executeQuery();
            System.out.println("+----------------+-----------------------+------------------+");
            System.out.println("| Reservation ID | Guest Name            | Room Number      |");
            System.out.println("+----------------+-----------------------+------------------+");
            while(resultSet.next()){
                int reservationId=resultSet.getInt("reservation_id");
                String guest_Name=resultSet.getString("guest_name");
                String reservationDate=resultSet.getTimestamp("resrevation_date").toString();
                System.out.printf("|%-16d|%-20s|-14s",reservationId,guest_Name,reservationDate);
                System.out.println("+----------------+-----------------------+------------------+");
            }

        }catch (SQLException e){
            e.printStackTrace();
        }

    }
private static void updateReservation(Connection connection,Scanner scanner){
        try{
            System.out.println("Enter the reservation Id to update:");
            int reservationId=scanner.nextInt();
            scanner.nextLine();

            if(!reservationExists(connection,reservationId)){
                System.out.println("Reservation not found for the given ID.");
                return;
            }

            System.out.println("Enter new guest name:");
            String guestName=scanner.nextLine();
            System.out.println("Enter new room number:");
            int newRoomNumber=scanner.nextInt();
            System.out.println("Enter new contact number:");
            String newContactNumber=scanner.next();

            String sql="update reservation set guest_name=?,room_number=?,contact_number=? where resrevation_id=?";
            PreparedStatement preparedStatement=connection.prepareStatement(sql);
            preparedStatement.setString(1,guestName);
            preparedStatement.setInt(2,newRoomNumber);
            preparedStatement.setString(3,newContactNumber);
            preparedStatement.setInt(4,reservationId);

            ResultSet resultSet=preparedStatement.executeQuery();
            if(resultSet.next()){
                int roomNumber= resultSet.getInt("room_number");
                System.out.println("Room number for Reservation ID " + reservationId+"and Guest"+ guestName +"is:"+roomNumber);
            }else{
                System.out.println("Reservation not found  for the given ID and guest name.");

            }

        }catch(SQLException e){
            e.printStackTrace();
        }
}
private static void deleteReservation(Connection connection,Scanner scanner) {
    try {
        System.out.println("Enter reservation Id to be deleted:");
        int reservationId = scanner.nextInt();
        if (!reservationExists(connection, reservationId)) {
            System.out.println("Reservation not found for the given ID.");
            return;
        }
        String sql = "delete from where reservation_id=?";
        PreparedStatement preparedStatement = connection.prepareStatement(sql);
        preparedStatement.setInt(1, reservationId);
        int affectedRows = preparedStatement.executeUpdate();
        if (affectedRows > 0) {
            System.out.println("Reservation deleted successfully!");

        } else {
            System.out.println("Reservation deletion failed.");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
private static boolean reservationExists(Connection connection,int reservationId){
        try{
            String sql="select reservation_id from reservation where reservation_id=?";
            PreparedStatement preparedStatement=connection.prepareStatement(sql);
            ResultSet resultSet=preparedStatement.executeQuery();
            return resultSet.next();
        }catch(SQLException e){
            e.printStackTrace();
        }
        return false;
}


public static void exit() throws InterruptedException {
    System.out.println("Existing System");
    int i=5;
    while(i!=0){
        System.out.println(".");
        Thread.sleep(450);
        i--;
    }
    System.out.println();
    System.out.println("Thanks for Using Hotel Reservation System..");

}




}
