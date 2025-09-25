package ticket.booking.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private String name;
    private String hashPassword;
    private String userId;
    private List<TicketList> ticketsBooked;

    public void printTickets(){
        if(ticketsBooked != null) {
            for (TicketList ticket : ticketsBooked) {
                System.out.println(ticket.getTicketInfo());
            }
        } else {
            System.out.println("No tickets booked yet.");
        }
    }

    // Getters and setters (required because no @Data)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getHashPassword() { return hashPassword; }
    public void setHashPassword(String hashPassword) { this.hashPassword = hashPassword; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public List<TicketList> getTicketsBooked() { return ticketsBooked; }
    public void setTicketsBooked(List<TicketList> ticketsBooked) { this.ticketsBooked = ticketsBooked; }
}
