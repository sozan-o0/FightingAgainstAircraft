// GameLevel1Activity.java
package com.example.finalproject;
public class GameLevel1Activity extends BaseLevelActivity {
    @Override protected int getLayoutId()      { return R.layout.activity_game_level1; }
    @Override protected int getLevelNumber()   { return 1; }
    @Override protected int getBackgroundRes() { return R.drawable.level1; }
    @Override protected int getEnemyRes()      { return R.drawable.plane99; }
    @Override protected Class<?> getNextLevelClass() { return GameLevel2Activity.class; }
}