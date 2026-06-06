// GameLevel6Activity.java
package com.example.finalproject;
public class GameLevel6Activity extends BaseLevelActivity {
    @Override protected int getLayoutId()      { return R.layout.activity_game_level1; }
    @Override protected int getLevelNumber()   { return 6; }
    @Override protected int getBackgroundRes() { return R.drawable.level6; }
    @Override protected int getEnemyRes()      { return R.drawable.plane88; }
    @Override protected Class<?> getNextLevelClass() { return GameLevel7Activity.class; }
}