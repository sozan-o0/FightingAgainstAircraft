
// GameLevel10Activity.java
package com.example.finalproject;
public class GameLevel10Activity extends BaseLevelActivity {
    @Override protected int getLayoutId()      { return R.layout.activity_game_level1; }
    @Override protected int getLevelNumber()   { return 10; }
    @Override protected int getBackgroundRes() { return R.drawable.level6; }
    @Override protected int getEnemyRes()      { return R.drawable.lastlevel; }
    @Override protected Class<?> getNextLevelClass() { return null; }
}