
// GameLevel8Activity.java
package com.example.finalproject;
public class GameLevel8Activity extends BaseLevelActivity {
    @Override protected int getLayoutId()      { return R.layout.activity_game_level1; }
    @Override protected int getLevelNumber()   { return 8; }
    @Override protected int getBackgroundRes() { return R.drawable.level8; }
    @Override protected int getEnemyRes()      { return R.drawable.plane33; }
    @Override protected Class<?> getNextLevelClass() { return GameLevel9Activity.class; }
}