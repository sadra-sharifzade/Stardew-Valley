package models.tools;

import models.*;

public class Hoe extends Tool {
    @Override
    public Result use(int direction) {
        User user = App.getCurrentUser();
        Tile tile = Game.getTile(direction);
        Ground ground = tile.getGround();

        if (user.getEnergy()<getEnergy(user)){
            return new Result(false, "you don't have enough energy !");
        }

        //energy decrease anyway
        user.increaseEnergy(-getEnergy(user));

        //should be simple ground and outside of buildings
        if (tile.getGameObject()!=null || tile.getBuilding()!=null){
            return new Result(false , "it works on simple ground only!");
        }

        if (ground.getRepresentation().equals("simple ground")){
            ground.setRepresentation("plowed ground");
            return new Result(true , "simple ground changed to plowed ground.");
        }else {
            return new Result(false , "It works on simple ground !");
        }
    }


    @Override
    public Result upgrade() {
        //TODO needs ahangary and inventory
        return null;
    }

    @Override
    public int getEnergy(User user) {
        int energyCost=0;
        if (toolLevel == ToolLevel.BASIC){
            energyCost=5;
        } else if (toolLevel == ToolLevel.COPPER) {
            energyCost = 4;
        }
        else if (toolLevel == ToolLevel.IRON) {
            energyCost = 3;
        }else if (toolLevel == ToolLevel.GOLD) {
            energyCost = 2;
        }else if (toolLevel == ToolLevel.IRIDIUM) {
            energyCost = 1;
        }

        if (user.getTavanaiiFarm() == 4){
            energyCost-=1;
        }
        return energyCost;
    }

}
