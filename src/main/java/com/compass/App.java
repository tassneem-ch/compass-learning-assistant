package com.compass;

import com.compass.cli.ConsoleApp;
import com.compass.data.DemoWorld;
import com.compass.data.SampleData;

/** Entry point: build the demo world, then hand it to the console. */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        DemoWorld world = SampleData.buildDemoWorld();
        new ConsoleApp(world).run();
    }
}
