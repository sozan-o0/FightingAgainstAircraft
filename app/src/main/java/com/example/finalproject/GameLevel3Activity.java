// GameLevel3Activity.java
package com.example.finalproject;
public class GameLevel3Activity extends BaseLevelActivity {
    @Override protected int getLayoutId()      { return R.layout.activity_game_level1; }
    @Override protected int getLevelNumber()   { return 3; }
    @Override protected int getBackgroundRes() { return R.drawable.level3; }
    @Override protected int getEnemyRes()      { return R.drawable.plane10; }
    @Override protected Class<?> getNextLevelClass() { return GameLevel4Activity.class; }
}