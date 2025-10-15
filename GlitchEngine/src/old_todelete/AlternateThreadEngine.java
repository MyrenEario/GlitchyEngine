package old_todelete;


import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.*;

import main.GameWorld;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryStack.*;
import static org.lwjgl.system.MemoryUtil.*;

import java.nio.IntBuffer;

public class AlternateThreadEngine {
	
	public static long window;
	
	public static boolean isRunning;
	
	
	
	AlternateGameLoopThread[] gameLoopThreads;
	long[] lastTickTimes;
	
	GameWorld world;
	
	public AlternateThreadEngine() {
		init();
		
		this.world = new GameWorld();
		
		gameLoopThreads = new AlternateGameLoopThread[2];
		lastTickTimes = new long[2];
		
		gameLoopThreads[0] = new AlternateGameLoopThread(this, 0, lastTickTimes);
		gameLoopThreads[1] = new AlternateGameLoopThread(this, 1, lastTickTimes);
		
		
	}
	
	public void init() {
		if ( !glfwInit() )
			throw new IllegalStateException("Unable to initialize GLFW");
		
		glfwDefaultWindowHints(); // optional, the current window hints are already the default
		glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE); // the window will stay hidden after creation
		glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE); // the window will be resizable

		window = glfwCreateWindow(300, 300, "Hello World!", NULL, NULL);
		if ( window == NULL )
			throw new RuntimeException("Failed to create the GLFW window");
		
		
		glfwSetKeyCallback(window, (window, key, scancode, action, mods) -> {
			if ( key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE )
				glfwSetWindowShouldClose(window, true); // We will detect this in the rendering loop
		});
		
		// Get the thread stack and push a new frame
		try ( MemoryStack stack = stackPush() ) {
			IntBuffer pWidth = stack.mallocInt(1); // int*
			IntBuffer pHeight = stack.mallocInt(1); // int*

			// Get the window size passed to glfwCreateWindow
			glfwGetWindowSize(window, pWidth, pHeight);

			// Get the resolution of the primary monitor
			GLFWVidMode vidmode = glfwGetVideoMode(glfwGetPrimaryMonitor());

			// Center the window
			glfwSetWindowPos(
				window,
				(vidmode.width() - pWidth.get(0)) / 2,
				(vidmode.height() - pHeight.get(0)) / 2
			);
		} // the stack frame is popped automatically

		// Make the OpenGL context current
		//glfwMakeContextCurrent(window);
		
		
		// Enable v-sync
		glfwSwapInterval(1);

		// Make the window visible
		glfwShowWindow(window);
		
		
	}
	
	
	public void run() {
		isRunning = true;
		for(int i=0; i < gameLoopThreads.length;i++) {
			new Thread(gameLoopThreads[i], "GameLoop"+i).start();
		}
		lastTickTimes[0] = -1L;
		System.out.println("Loop started");
	}
	
	
	
}
