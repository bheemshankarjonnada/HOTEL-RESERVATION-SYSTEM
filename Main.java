
import java.sql.*;
import java.util.Scanner;


//HOTEL RESERVATION SYSTEM USING JDBC and MySQL

public class Main {

    private static final String url = "jdbc:mysql://localhost:3306/hotel";

    private static final String user = "user_name";

    private static final String password = "password";

    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(url, user, password)) {
            System.out.println("connection is established successfully");
            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.println();
                System.out.println("HOTEL RESERVATION SYSTEM");
                System.out.println("1.New Reservation");
                System.out.println("2.View Reservations");
                System.out.println("3.Get room_no");
                System.out.println("4.Update Reservation");
                System.out.println("5.Delete Reservation");
                System.out.println("0.Exit");
                System.out.print("Enter Your Choice : ");
                int choice = scanner.nextInt();
                switch (choice) {
                    case 1:
                        NewReservation(con, scanner);
                        break;
                    case 2:
                        ViewReservation(con);
                        break;
                    case 3:
                        GetRoom_no(con, scanner);
                        break;
                    case 4:
                        UpdateReservation(con, scanner);
                        break;
                    case 5:
                        DeleteReservation(con, scanner);
                        break;
                    case 0:
                        exit();
                        scanner.close();
                        return;
                    default:
                        System.out.println("invalid choice");

                }
            }
        }
        catch(SQLException e){
            System.out.println(e.getMessage());

        }
    }

    private static void NewReservation(Connection con, Scanner scanner) throws SQLException {
        try {
            System.out.print("Enter Room Number : ");
            int room_no = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Enter Customer Name :");
            String name = scanner.nextLine();

            System.out.print("Enter Customer Number : ");
            String number = scanner.nextLine();

            String sql = "INSERT INTO reservation(room_no,guest_name,contact_no)VALUES(?,?,?)";

            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1,room_no);
                stmt.setString(2,name);
                stmt.setString(3,number);
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("rows affected successfully");
                } else {
                    System.out.println("something went wrong");

                }
            }


        } catch (SQLException e) {
            System.out.println(e.getMessage());

        }


    }


    private static void ViewReservation(Connection con) throws SQLException{
        try(Statement stmt = con.createStatement()) {
            String query="SELECT reservation_id,guest_name,room_no,contact_no,reservation_date FROM reservation";
            ResultSet rs = stmt.executeQuery(query);
            System.out.println("HOTEL RESERVATION LIST : ");
            System.out.println("------------------------------------------------------------------------------------------------");
            while(rs.next()){
                int id = rs.getInt("reservation_id");
                String name = rs.getString("guest_name");
                int room_no = rs.getInt("room_no");
                String contact_no = rs.getString("contact_no");
                String reserve_date = rs.getString("reservation_date");
                System.out.println((" | ")+id+(" | ")+" Name : "+name+(" | ")+" Room: " +room_no+(" | ")+" Contact: "+contact_no+(" | ")+" Date: "+reserve_date+(" | "));
                System.out.println("------------------------------------------------------------------------------------------------");


            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

}

   private static void GetRoom_no(Connection con , Scanner scanner){
        try{
            System.out.print("Enter Customer_Id : ");
            int id=scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter the customer name : ");
            String name = scanner.nextLine();

            String query2 = "SELECT room_no FROM reservation WHERE reservation_id=? AND guest_name=?";

            try(PreparedStatement ps = con.prepareStatement(query2)){
                ps.setInt(1,id);
                ps.setString(2,name);
                ResultSet rs1 = ps.executeQuery();
                if(rs1.next()){
                    int room_no= rs1.getInt("room_no");
                    System.out.println(" Room no : "+room_no);
                    System.out.println(" ID : "+id);
                    System.out.println(" Guest Name : "+name);
                }
                else{
                    System.out.println(" SORRY The Reservation Id is not Found and Exist! ");
                }

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }

}

   private static void UpdateReservation(Connection con, Scanner scanner){
    System.out.print("Enter the Reservation ID: ");
    int id = scanner.nextInt();
    String query = "SELECT reservation_id FROM reservation WHERE reservation_id=?";
    try(PreparedStatement ps = con.prepareStatement(query)){
        ps.setInt(1,id);
        ResultSet rs = ps.executeQuery();
        if(!rs.next()) {
            System.out.println("Reservation Id is NOt Found check again");
            return;
        }
        System.out.println("What do You want to Update ? ");
        System.out.println("1.Customer Name");
        System.out.println("2.Contact Number");
        System.out.println("3.Room_no");
        int decision = scanner.nextInt();
        scanner.nextLine();
        int rowUpdate=0;
        PreparedStatement ps1;
            switch(decision){
                case 1 :
                    System.out.print("Enter New Customer Name : ");
                    String name=scanner.nextLine();
                    String query1="UPDATE reservation SET guest_name=? WHERE reservation_id=?";
                    ps1 = con.prepareStatement(query1);
                    ps1.setString(1,name);
                    ps1.setInt(2,id);
                    rowUpdate=ps1.executeUpdate();
                    break;
                case 2 :
                    System.out.print("Enter New Contact No : ");
                    String number = scanner.nextLine();
                    String query2= "UPDATE reservation SET contact_no=? WHERE reservation_id=?";
                    ps1=con.prepareStatement(query2);
                    ps1.setString(1,number);
                    ps1.setInt(2,id);
                    rowUpdate=ps1.executeUpdate();
                    break;
                case 3 :
                    System.out.print("Enter New Room_no : ");
                    int room_no=scanner.nextInt();
                    scanner.nextLine();
                    String query3="UPDATE reservation SET room_no=? WHERE reservation_id=?";
                    ps1=con.prepareStatement(query3);
                    ps1.setInt(1,room_no);
                    ps1.setInt(2,id);
                    rowUpdate=ps1.executeUpdate();
                    break;
                default :
                    System.out.println(" Invalid Choice : ");


            }
            if(rowUpdate>0){
                System.out.println("Rows Updated Successfully 👍👍");
            }
            else{
                System.out.println("Something went Wrong 👎");
            }
        } catch (SQLException ex) {
        throw new RuntimeException(ex);
    }

}
   private static void DeleteReservation(Connection con, Scanner scanner) throws SQLException {
    System.out.print("Enter the Reservation_id : ");
    int reserve_id = scanner.nextInt();
    scanner.nextLine();
    String CheckQuery = "SELECT room_no, guest_name FROM reservation WHERE reservation_id = ?;";
    try(PreparedStatement preparedStatement = con.prepareStatement(CheckQuery)){
        preparedStatement.setInt(1, reserve_id);
        ResultSet rs = preparedStatement.executeQuery();
        if(!(rs.next())) {
            System.out.println("Record is not Found");
            return;
        }
        System.out.println("Name : " + rs.getString("guest_name") + ", Room_id : " + rs.getInt("room_no"));
    }

    System.out.print("Do You want to delete the Record ? (Y/N) : ");
    String choose = scanner.nextLine().toUpperCase();
    if (!choose.equals("N")) {
        String Delete = "DELETE FROM reservation WHERE reservation_id=?";
        try (PreparedStatement ps2 = con.prepareStatement(Delete)) {
            ps2.setInt(1, reserve_id);
            int rowDeleted = ps2.executeUpdate();
            if (rowDeleted > 0) {
                System.out.println("Record Deleted Successfully 👍👍");
            }
        }
    } else {
        System.out.println("Record is not Deleted ");
    }


}

 private static void exit(){
       try{
           int n=5;
           System.out.print("System Exit");
           while(n!=0){
               Thread.sleep(450);
               System.out.print(".");
               n--;
           }

       } catch (InterruptedException e) {
           throw new RuntimeException(e);
       }
    System.out.println();
    System.out.println("Thanks for Using Hotel Reservation System 🙏 ");
}
}


