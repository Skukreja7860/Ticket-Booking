package ticket.booking.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Train {
    private String trainId;
    private String trainNo;
    private String trainName;
    private List<List<Integer>> seats;
    private List<String> stations;
    private Map<String, String> stationTimes;

    public String getTrainInfo(){
        return String.format("Train ID: %s Train No: %s Train Name: %s", trainId, trainNo, trainName);
    }
}
