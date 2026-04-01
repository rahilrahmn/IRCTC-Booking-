package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class trainService implements AutoCloseable{
    private List<Train> trainList;
    private ObjectMapper objectMapper=new ObjectMapper();
    private static final String TRAIN_PATH = "app/src/main/java/ticket/booking/localDb/trains.json";
    public trainService() throws IOException {
        File file=new File(TRAIN_PATH);
        trainList=objectMapper.readValue(file,new TypeReference<List<Train>>(){});

    }
    public List<Train> searchTrains(String source,String destination){
        return trainList.stream().filter(train->validTrain(train,source,destination)).collect(Collectors.toList());
    }
    private boolean validTrain(Train train,String source,String destination){
        List<String> stationOrder=train.getStations();
        int sourceIndex=stationOrder.indexOf(source.toLowerCase());
        int destIndex=stationOrder.indexOf(destination.toLowerCase());
        return sourceIndex != -1 && destIndex != -1 && sourceIndex<destIndex;
    }
    public void updateTrain(Train updatedTrain) throws IOException {
    for(int i=0;i<trainList.size();i++){
        if(trainList.get(i).getTrainId().equals(updatedTrain.getTrainId())){
            trainList.set(i,updatedTrain);
            break;
        }


    }
    File file=new File(TRAIN_PATH);
    objectMapper.writeValue(file,trainList);
    }

    @Override
    public void close() {

    }
}
