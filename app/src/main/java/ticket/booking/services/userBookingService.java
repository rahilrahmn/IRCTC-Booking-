package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.*;

public class userBookingService implements AutoCloseable {
    private User user;
    private List<User> userList;
    private static final String USER_PATH ="app/src/main/java/ticket/booking/localDb/users.json";
    private ObjectMapper objectMapper =new ObjectMapper();
    public userBookingService(User user1) throws IOException {
        this.user=user1;

        userList=loadUser();


    }
    public userBookingService() throws IOException{
        userList=loadUser();
    }
    public List<User> loadUser() throws IOException{
        File users=new File(USER_PATH);
        return objectMapper.readValue(users, new TypeReference<List<User>>() {
        });
    }
    public boolean loginUser(){
        Optional<User> foundUser=userList.stream().filter(user1->{
            return user1.getName().equalsIgnoreCase(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(),user1.getHashPassword());
        }).findFirst();
        return foundUser.isPresent();
    }
    public boolean signUp(User user1){
        try{
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        }
        catch(IOException ex){
            return Boolean.FALSE;
        }
    }
    private void saveUserListToFile() throws IOException{
        File usersFile=new File(USER_PATH);
        objectMapper.writeValue(usersFile,userList);
    }
    public void fetchBooking(){
        user.printTickets();
    }
    public boolean cancelBooking(String ticketId){
    Optional<Ticket> ticketToRemove=user.getTicketsBooked().stream().filter(t-> t.getTicketId().equalsIgnoreCase(ticketId)).findFirst();
    if(ticketToRemove.isPresent()){
        user.getTicketsBooked().remove(ticketToRemove.get());
        try{
            updateUserInList(user);
            saveUserListToFile();
            return true;
        }
        catch(IOException e){
            System.out.println("Error saving changes to database: " + e.getMessage());
            return false;
        }

    }
    return false;
    }
    private void updateUserInList(User updatedUser){
        for(int i=0;i<userList.size();i++){
            if(userList.get(i).getUserId().equalsIgnoreCase(updatedUser.getUserId())){
                userList.set(i,updatedUser);
                break;
            }
        }
    }
    public List<Train> getTrains(String source, String dest){
        try(trainService trainservice=new trainService()) {
            return trainservice.searchTrains(source, dest);
        }

            catch(IOException ex){
            return new ArrayList<>();
        }
    }
    public boolean bookTicket(String trainId,String source,String destination,int row,int seat){
        try(trainService trainservice=new trainService() ){
            Optional<Train> trainOpt=trainservice.searchTrains(source,destination).stream().filter(t-> t.getTrainId().equals(trainId)).findFirst();
        if(!trainOpt.isPresent()){
            System.out.println("no train found");
            return false;
        }
        Train train=trainOpt.get();
        List<List<Integer>> trainSeats=train.getSeats();
        if(trainSeats.get(row).get(seat)==0){
            trainSeats.get(row).set(seat,1);
            train.setSeats(trainSeats);

            Ticket ticket=new Ticket(UUID.randomUUID().toString(),user.getUserId(),source,destination,new Date(),train);
            user.getTicketsBooked().add(ticket);
            updateUserInList(user);
            saveUserListToFile();
            trainservice.updateTrain(train);
            System.out.println("Seat booked! Ticket ID: " + ticket.getTicketId());
            return true;
        }
        else{
            System.out.println("Seat already booked. Please choose another.");
            return false;
        }
        }catch(IOException ex){
            System.out.println("Seat already booked. Please choose another.");
            return false;
        }
    }

    @Override
    public void close() {

    }
}
