// GameLevel4Activity.java
package com.example.finalproject;
public class GameLevel4Activity extends BaseLevelActivity {
    @Override protected int getLayoutId()      { return R.layout.activity_game_level1; }
    @Override protected int getLevelNumber()   { return 4; }
    @Override protected int getBackgroundRes() { return R.drawable.level4; }
    @Override protected int getEnemyRes()      { return R.drawable.plane11; }
    @Override protected Class<?> getNextLevelClass() { return GameLevel5Activity.class; }
}