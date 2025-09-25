package ticket.booking.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketList {
    private String ticketId;
    private String dateOfTravel;
    private Train train;
    private String source;
    private String destination;
    private String userId;

    public String getTicketInfo() {
        return String.format("Ticket Id: %s belongs to User: %s from %s to %s on %s",
                ticketId, userId, source, destination, dateOfTravel);
    }
}
