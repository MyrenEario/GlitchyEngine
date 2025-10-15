package main;
import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.*;

public class GameTick implements Runnable{
	
	public static boolean currently_rendering= false;

	enum RenderMode{
		NEVER,
		ALWAYS,
		NOW_OR_NEVER,
	};
	
	GameWorld world;
	RenderMode renderMode;
	
	
	public GameTick(GameWorld world) {
		this(world, RenderMode.NOW_OR_NEVER);
	}
	
	public GameTick(GameWorld world, RenderMode renderMode) {
		this.world = world;
		this.renderMode = renderMode;
	}
	
	@Override
	public void run() {
		try {
			world.update();
			if(renderMode == RenderMode.ALWAYS || (renderMode == RenderMode.NOW_OR_NEVER && !currently_rendering)) {
				System.out.println("Try render");
				render();
			}
		}catch(Throwable t) {
			handleThrowable(t);
		}
	}
	
	public void handleThrowable(Throwable t) {
		//TODO: Summon crash demon
	}
	
	
	public synchronized void render() {
		currently_rendering = true;
		System.out.println("Taking over current context " + Thread.currentThread().getName());
		GLFW.glfwMakeContextCurrent(CoreEngine.window);
		GL.setCapabilities(CoreEngine.glCapabilities);
		world.render();
		GLFW.glfwMakeContextCurrent(0);
		currently_rendering = false;
	}

	
	
}
