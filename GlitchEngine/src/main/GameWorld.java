package main;



import org.lwjgl.opengl.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

public class GameWorld {
	
	public void update() {
		System.out.println("update" + Thread.currentThread().getName());
		
	}
	
	public void render() {
		System.out.println("render" + Thread.currentThread().getName() );

		
		// Set the clear color
		glClearColor(1.0f, 0.0f, 0.0f, 0.0f);

		glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT); // clear the framebuffer

		glfwSwapBuffers(CoreEngine.window); // swap the color buffers

		// Poll for window events. The key callback above will only be
		// invoked during this call.
		glfwPollEvents();
		
		System.out.println("Finished render");
		
	}
}
