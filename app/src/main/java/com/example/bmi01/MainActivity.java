package com.example.bmi01;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.DialogInterface;

import android.view.Menu;
import android.view.MenuItem;
import android.view.ContextMenu;
import android.net.Uri;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;



public class MainActivity extends AppCompatActivity {
    EditText vHeight, vWeight;
    Button submitButton;
    Button aboutButton;


    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //**把这个 Toolbar 替代系统默认的 ActionBar**
        setSupportActionBar(findViewById(R.id.toolbar));

        vHeight     = findViewById(R.id.heightET);
        vWeight     = findViewById(R.id.weightET);
        submitButton = findViewById(R.id.reportBtn);

        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String height = vHeight.getText().toString();
                String weight = vWeight.getText().toString();
                if (height.equals("") || weight.equals("")) {
                    Toast.makeText(MainActivity.this, R.string.bmi_warning, Toast.LENGTH_LONG).show();
                } else {
                    savePreferences(height, weight);                 // 第 47–49 页
                    Intent intent = new Intent(getApplicationContext(), ReportActivity.class);
                    Bundle bundle = new Bundle();
                    bundle.putString("height", height);              // 只传字符串
                    bundle.putString("weight", weight);
                    intent.putExtras(bundle);
                    startActivity(intent);
                }
            }
        });


        aboutButton = (Button) findViewById(R.id.aboutBtn);

        //把 About 按钮的监听简化成：
        // aboutButton：已经findViewById找到的按钮对象
        // setOnClickListener()：给按钮设置【单击监听器】
        // v -> showAboutDialog() 是 Lambda 表达式，简写点击事件
        aboutButton.setOnClickListener(v -> showAboutDialog());

        // 1. findViewById(R.id.imageView)：找到布局中id为imageView的控件（ImageView）
        // 2. registerForContextMenu(控件)：给这个控件【注册上下文菜单（ContextMenu）】
        registerForContextMenu(findViewById(R.id.imageView));

    }



    public void savePreferences(String h, String w) {
        SharedPreferences pref = getSharedPreferences("BMI", MODE_PRIVATE);
        pref.edit().putString("height", h).putString("weight", w).apply();
    }
    public void loadPreferences() {
        SharedPreferences pref = getSharedPreferences("BMI", MODE_PRIVATE);
        vHeight.setText(pref.getString("height", ""));
        vWeight.setText(pref.getString("weight", ""));
    }
    @Override protected void onStart() {
        super.onStart();
        loadPreferences();
    }



    //把 res/menu/menu_options.xml 渲染成顶部 ActionBar/Toolbar 上的菜单项与 ⋮ 溢出菜单；返回 true 表示允许显示该菜单。
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        return true;
    }

    //监听顶部栏或溢出菜单中某个条目被点击的事件，根据 item.getItemId() 分发到对应方法：
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_about)    { showAboutDialog(); return true; }
        if (id == R.id.menu_wiki)     { openWiki();       return true; }
        if (id == R.id.menu_exit)     { finish();         return true; }
        if (id == R.id.menu_lang_en)  { switchLanguage("en");    return true; }
        if (id == R.id.menu_lang_zh)  { switchLanguage("zh-CN"); return true; }
        return super.onOptionsItemSelected(item);
    }

    //当用户长按某个已通过 registerForContextMenu(v) 绑定的控件时触发，把 res/menu/menu_context.xml 加载为浮动上下文菜单。
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, v, info);
        getMenuInflater().inflate(R.menu.menu_context, menu);
    }

    //监听长按弹出的上下文菜单条目点击事件，目前把 About BMI 和 BMI Wiki 复用了和 OptionsMenu 一样的处理方法（showAboutDialog()、openWiki()）。
    @Override
    public boolean onContextItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_ctx_about) { showAboutDialog(); return true; }
        if (id == R.id.menu_ctx_wiki)  { openWiki();       return true; }
        return super.onContextItemSelected(item);
    }

   // 构建并显示一个 AlertDialog 弹窗，标题为 R.string.about_button，正文为 R.string.about_msg，带有一个“确定/OK”（R.string.ok）按钮，点击后关闭弹窗（null 表示无需额外回调）。
    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about_button)
                .setMessage(R.string.about_msg)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    //通过隐式 Intent(Intent.ACTION_VIEW, Uri.parse(...)) 拉起系统浏览器或支持该链接的应用，打开英文维基百科的 BMI 页面
    private void openWiki() {
        startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://en.wikipedia.org/wiki/Body_mass_index")));
    }

    //使用 AppCompatDelegate.setApplicationLocales(...) 动态切换应用的语言区域（如 "en"、"zh-CN"），触发界面多语言刷新。
    private void switchLanguage(String tag) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag));
    }

}
