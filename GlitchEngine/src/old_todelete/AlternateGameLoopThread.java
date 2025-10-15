package old_todelete;

import static org.lwjgl.glfw.GLFW.glfwMakeContextCurrent;

import main.GameWorld;

public class AlternateGameLoopThread implements Runnable{
	
	public final long tickLength = 1000L;
	
	GameWorld world;
	
	int selfId; //Id of this thread
	int otherId; //Id of thread for which it waits
	long[] lastTickTimes;
	
	long maxWaitLength;
	
	public AlternateGameLoopThread(AlternateThreadEngine engine, int id, long[] lastTickTimes) {
		selfId = id;
		otherId = ( selfId + 1 ) % engine.gameLoopThreads.length;
		this.lastTickTimes = lastTickTimes;
		this.world = engine.world;
		
		lastTickTimes[selfId] = 0L;
		
		maxWaitLength = tickLength * lastTickTimes.length;
		

	}
	
	
	
	@Override
	public void run() {
		glfwMakeContextCurrent(AlternateThreadEngine.window);
		
		long currentTime;
		long otherDelta;
		long otherLastTime = 0L;
		while(AlternateThreadEngine.isRunning) {
			currentTime = System.currentTimeMillis();
			
			while (otherLastTime == lastTickTimes[otherId] && currentTime - lastTickTimes[selfId] < maxWaitLength) {
				try {
					Thread.sleep(Math.min(tickLength, maxWaitLength - currentTime + lastTickTimes[selfId]));
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
				currentTime = System.currentTimeMillis();
			}
			
			otherDelta = currentTime - lastTickTimes[otherId];
			
			
			otherLastTime = lastTickTimes[otherId];
			
			if(otherDelta < tickLength) {
				try {
					Thread.sleep(Math.max(1L, tickLength - otherDelta));
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
			
			lastTickTimes[selfId] = System.currentTimeMillis();
			world.update();
			System.out.println(selfId);
			
			
		}
		
		
		
	}
	
}
