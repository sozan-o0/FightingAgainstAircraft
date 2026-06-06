package com.example.finalproject;
public class GameLevel2Activity extends BaseLevelActivity {
    @Override protected int getLayoutId()      { return R.layout.activity_game_level1; }
    @Override protected int getLevelNumber()   { return 2; }
    @Override protected int getBackgroundRes() { return R.drawable.level2; }
    @Override protected int getEnemyRes()      { return R.drawable.plane66; }
    @Override protected Class<?> getNextLevelClass() { return GameLevel3Activity.class; }
}