package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.chess.architecture.ports.ViewSerializer;

public class GsonViewSerializer implements ViewSerializer {
    private final Gson gson = new Gson();

    @Override
    public String serialize(Object view) {
        return gson.toJson(view);
    }
}