// GameLevel9Activity.java
package com.example.finalproject;
public class GameLevel9Activity extends BaseLevelActivity {
    @Override protected int getLayoutId()      { return R.layout.activity_game_level1; }
    @Override protected int getLevelNumber()   { return 9; }
    @Override protected int getBackgroundRes() { return R.drawable.level9; }
    @Override protected int getEnemyRes()      { return R.drawable.plane77; }
    @Override protected Class<?> getNextLevelClass() { return GameLevel10Activity.class; }
}