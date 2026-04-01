package ticket.booking;

import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.services.userBookingService;
import ticket.booking.util.UserServiceUtil;

import java.io.IOException;
import java.util.*;

public class App {


    public static void main(String[] args) {
    System.out.println("Ticket Booking System");
    Scanner scanner=new Scanner(System.in);
    int option=0;
        userBookingService userbookingservice;
        try{
            userbookingservice=new userBookingService();
        }
        catch(IOException ex){
            System.out.println("something wrong"+ ex.getMessage());
            return;
        }
        while(option!=7){
            System.out.println("Choose Option:");
            System.out.println("1-signup");
            System.out.println("2-Login");
            System.out.println("3-fetch booking");
            System.out.println("4-search Trains");
            System.out.println("5-Book a seat");
            System.out.println("6-cancel booking");
            System.out.println("7-Exit");
            option=scanner.nextInt();
            switch(option){
                case 1:
                    System.out.println("Enter the name to signup");
                    String nameToSignUp=scanner.next();
                    System.out.println("Enter the password");
                    String passwordToSignUp=scanner.next();
                    User userToSignUp=new User(nameToSignUp,passwordToSignUp, UserServiceUtil.hashPassword(passwordToSignUp),new ArrayList<>(), UUID.randomUUID().toString());
                    userbookingservice.signUp(userToSignUp);
                    break;
                case 2:
                    System.out.println("enter the name to login");
                    String nameToLogin=scanner.next();
                    System.out.println("enter the password");
                    String passwordToLogin =scanner.next();
                    User userToLogin=new User(nameToLogin,passwordToLogin,UserServiceUtil.hashPassword(passwordToLogin),new ArrayList<>(),UUID.randomUUID().toString());
                    try{
                        userbookingservice=new userBookingService(userToLogin);
                    }
                    catch(IOException ex){
                        System.out.println("Seat already booked. Please choose another.");
                        break;
                    }
                    if (userbookingservice.loginUser()) {
                        System.out.println("Login successful! Welcome, " + nameToLogin);
                    } else {
                        System.out.println("Invalid name or password.");
                    }
                    break;

                case 3:
                    System.out.println("Booking fetched");
                    userbookingservice.fetchBooking();
                    break;
                case 4:
                    System.out.println("select source station");
                    String source=scanner.next();
                    System.out.println("enter the destination");
                    String destination=scanner.next();
                    List<Train> trains=userbookingservice.getTrains(source,destination);
                    int index=1;
                    for(Train t: trains){
                        System.out.println(index+"Train Id :" + t.getTrainId());
                        for(Map.Entry<String,String> entry: t.getStationTimes().entrySet()){
                            System.out.println("station :"+entry.getKey()+"time :"+entry.getValue());
                        }
                        index++;
                    }
                    System.out.println("enter 1 2 3 train for booking");
                    Train trainSelectedForBooking=trains.get(scanner.nextInt()-1);
                    List<List<Integer>> seatMap = trainSelectedForBooking.getSeats();
                    System.out.println("Seat map — 0: Available | 1: Booked");
                    for (int r = 0; r < seatMap.size(); r++) {
                        System.out.print("Row " + r + ": ");
                        for (int s = 0; s < seatMap.get(r).size(); s++) {
                            System.out.print(seatMap.get(r).get(s) + " ");
                        }
                        System.out.println();
                    }
                    System.out.println("Enter row number:");
                    int row = scanner.nextInt();
                    System.out.println("Enter seat number:");
                    int seat = scanner.nextInt();


                    userbookingservice.bookTicket(
                            trainSelectedForBooking.getTrainId(), source, destination, row, seat
                    );
                    break;
                case 5:
                    System.out.println("Enter Ticket ID to cancel:");
                    String ticketId = scanner.next();
                    boolean cancelled = userbookingservice.cancelBooking(ticketId);
                    System.out.println(cancelled ? "Booking cancelled successfully." : "Ticket ID not found.");
                    break;
            }
        }
    }
}
