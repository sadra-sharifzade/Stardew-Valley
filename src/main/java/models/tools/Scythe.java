package models.tools;
import models.*;

public class Scythe extends Tool {
    public Scythe() {
        super(0,0,0,"S","scythe");
    }
    @Override
    public Result use(int direction) {
        if (direction <1 || direction > 9 || direction == 5){
            return new Result(false , "invalid direction!");
        }

        Game game = App.getCurrentGame();
        User user = game.getCurrentPlayer();
        Tile tile = user.getTile(direction);

        if (tile == null) {
            return new Result(false , "out of map!");
        }

        if (user.getEnergy()<getEnergy(user)){
            return new Result(false, "you don't have enough energy !");
        }

        //energy decrease anyway
        user.increaseEnergy(-getEnergy(user));

        GameObject gameObject = tile.getGameObject();

        if (gameObject.getName().equals("empty")){
            return new Result(false , "nothing here!");
        }

        if (gameObject.getName().equals("grass")){
            tile.setGameObject(ObjectsRegistry.create("empty"));
            return new Result(true , "you cut the grass.");
        }

        if (gameObject.getName().equals("fiber")){
            tile.setGameObject(ObjectsRegistry.create("empty"));
            boolean isSuccessful = user.getInventory().addToInventory("fiber" , 1);

            if (!isSuccessful){
                return new Result(false , "the inventory is full!");
            }
            return new Result(true , "you cut the fiber.");
        }

        //TODO crop and tree products  @100ra
      return null;
    }

    @Override
    public int getEnergy(User user) {
        return 2;
    }
}
