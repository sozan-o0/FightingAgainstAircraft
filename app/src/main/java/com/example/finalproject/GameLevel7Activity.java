// GameLevel7Activity.java
package com.example.finalproject;
public class GameLevel7Activity extends BaseLevelActivity {
    @Override protected int getLayoutId()      { return R.layout.activity_game_level1; }
    @Override protected int getLevelNumber()   { return 7; }
    @Override protected int getBackgroundRes() { return R.drawable.level7; }
    @Override protected int getEnemyRes()      { return R.drawable.plane55; }
    @Override protected Class<?> getNextLevelClass() { return GameLevel8Activity.class; }
}