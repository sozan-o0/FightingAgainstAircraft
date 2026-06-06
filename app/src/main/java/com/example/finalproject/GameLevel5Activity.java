// GameLevel5Activity.java
package com.example.finalproject;
public class GameLevel5Activity extends BaseLevelActivity {
    @Override protected int getLayoutId()      { return R.layout.activity_game_level1; }
    @Override protected int getLevelNumber()   { return 5; }
    @Override protected int getBackgroundRes() { return R.drawable.level5; }
    @Override protected int getEnemyRes()      { return R.drawable.plane22; }
    @Override protected Class<?> getNextLevelClass() { return GameLevel6Activity.class; }
}