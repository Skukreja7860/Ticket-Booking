package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ticket.booking.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TrainService {

    private List<Train> trainList;
    private final ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private static final String TRAINS_PATH = "app/src/main/resources/localDB/trains.json";

    public TrainService() throws IOException {
        loadTrains();
    }

    public void loadTrains() throws IOException {
        File file = new File(TRAINS_PATH);
        if (!file.exists() || file.length() == 0) {
            trainList = new java.util.ArrayList<>();
        } else {
            trainList = objectMapper.readValue(file, new TypeReference<List<Train>>() {});
        }
    }

    // Case-insensitive search for source and destination
    public List<Train> searchTrains(String source, String destination) {
        String src = source.toLowerCase();
        String dest = destination.toLowerCase();
        return trainList.stream()
                .filter(train -> validTrain(train, src, dest))
                .collect(Collectors.toList());
    }

    public boolean validTrain(Train train, String source, String destination) {
        List<String> stationsOrder = train.getStations().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        int sourceIndex = stationsOrder.indexOf(source);
        int destinationIndex = stationsOrder.indexOf(destination);
        return sourceIndex != -1 && destinationIndex != -1 && sourceIndex < destinationIndex;
    }

    public void addTrain(Train newTrain) throws IOException {
        Optional<Train> existingTrain = trainList.stream()
                .filter(train -> train.getTrainId().equalsIgnoreCase(newTrain.getTrainId()))
                .findFirst();

        if (existingTrain.isPresent()) {
            updateTrain(newTrain);
        } else {
            trainList.add(newTrain);
            saveTrainToFile();
        }
    }

    public void updateTrain(Train updatedTrain) throws IOException {
        OptionalInt index = IntStream.range(0, trainList.size())
                .filter(i -> trainList.get(i).getTrainId().equalsIgnoreCase(updatedTrain.getTrainId()))
                .findFirst();
        if (index.isPresent()) {
            trainList.set(index.getAsInt(), updatedTrain);
        } else {
            trainList.add(updatedTrain);
        }
        saveTrainToFile();
    }

    public void saveTrainToFile() throws IOException {
        objectMapper.writeValue(new File(TRAINS_PATH), trainList);
    }

    public Optional<Train> findTrainById(String trainId) {
        return trainList.stream()
                .filter(train -> train.getTrainId().equalsIgnoreCase(trainId))
                .findFirst();
    }

    public void fetchSeats(String trainId) {
        findTrainById(trainId).ifPresent(train -> {
            List<List<Integer>> seats = train.getSeats();
            System.out.println("🪑 Seat Layout for Train: " + train.getTrainName());
            for (int i = 0; i < seats.size(); i++) {
                System.out.print("Row " + (i + 1) + ": ");
                System.out.println(seats.get(i));
            }
        });
    }

    // New method to get all trains
    public List<Train> getAllTrains() {
        return trainList;
    }
}
