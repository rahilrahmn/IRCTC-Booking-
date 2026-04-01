package ticket.booking.entities;

import java.util.List;

public class User {
    private String name;
    private String password;
    private String HashPassword;
    private List<Ticket> ticketsBooked;
    private String userId;
    public User(String name,String pass,String Hashpass,List<Ticket> ticketsbooked,String userid){
        this.name=name;
        this.password=pass;
        this.HashPassword=Hashpass;
        this.ticketsBooked=ticketsbooked;
        this.userId=userid;
    }
    public User(){}
    public String getName(){
        return name;
    }
    public String getPassword(){
        return password;

    }
    public String getHashPassword(){
        return HashPassword;
    }
    public List<Ticket> getTicketsBooked(){
        return ticketsBooked;
    }
    public String getUserId(){
        return userId;
    }
    public void printTickets(){
        for(int i=0;i<ticketsBooked.size();i++){
            System.out.println(ticketsBooked.get(i).getTicketInfo());
        }
    }
    public void setName(String name){
        this.name=name;
    }
    public void setPassword(String pass){
        this.password=pass;
    }
    public void setHashPassword(String Hashpass){
        this.HashPassword=Hashpass;
    }
    public void setTicketsBooked(List<Ticket> ticketsbooked){
        this.ticketsBooked=ticketsbooked;
    }
    public void setUserId(String userid){
        this.userId=userid;
    }

}
