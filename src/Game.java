import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import game2D.*;

// Student ID: 3057635

@SuppressWarnings("serial")

public class Game extends GameCore 
{
	// Useful game constants
	static int screenHeight = 600;
	static int screenWidth = 1000;

	// Game constants
    float 	lift = 0.003f;
    float	gravity = 0.0002f;
    float	up = -0.30f;
    float	moveSpeed = 0.20f;
    float 	enemySpeed = 0.08f;
    
    // Game state flags
    boolean inWelcomeScreen = true;
    boolean inControlsScreen = false;
    boolean inSelectionScreen = false;
    boolean inWinScreen = false;
    boolean levelUnlocked = false;
    boolean charSelected = false; 
    boolean levelSelected = false;
    boolean noSelection = false;
    boolean debug = false;	
    
    // Sprite state flags
    boolean runLeft = false;
    boolean jump = false;
    boolean attack = false;
    boolean gravBool = true;
    boolean hurt = false;
    boolean dead = false;
    boolean runRight = false;
    
    boolean collidedLeft = false;
    boolean collidedRight = false;
    boolean collidedTop = false;
    boolean collidedWithEnemy = false;
    
    boolean enemyR = false;
    
    //Sound boolean flags
    boolean deadSoundPlayed = false;
    boolean hitSoundPlayed = false;

    // Game resources
    //-----------------------
    // Welcome screen resources
    Image bgImage, winBg, selectBg, playBtn, nextBtn, controlsBtn, controlsPop,
    	forestIcon, darkforestIcon, lockedIcon, playersIcon;
    Sprite previewGirl = null;
    Sprite previewBoy = null;
    // Other screen resources
    ArrayList<Image>		backgrounds = new ArrayList<Image>();
    Animation landing, rAnim, lAnim, hAnim, jAnim, aAnim, dAnim, ba, ba2, bh, bh2;
    
    Sprite player = null;   
    String character = "girl";
    String level = "forest";
    
    // Sprite and tile related arraylists
    ArrayList<Sprite>   playerModes = new ArrayList<Sprite>();
    ArrayList<Sprite> 	clouds = new ArrayList<Sprite>();
    ArrayList<Sprite> 	enemies = new ArrayList<Sprite>();
    ArrayList<Tile>		collidedTiles = new ArrayList<Tile>();
    ArrayList<Integer>  enemyHurt = new ArrayList<Integer>(enemies.size());    
    
    // The tilemap
    TileMap tmap = new TileMap();
    
    int total;         	// The score will be the total number of diamonds collected
    int	health;			// The number of health points available to the player   
    
    // Variables for the parallax background
    int fX1 = 0; int mX1 = 0; int cX1 = 0;
    int fX2 = screenWidth;
    int mX2 = screenWidth;
    int cX2 = screenWidth;
    
    // MIDI track player
    PlayMIDI midiPlayer;


    /**
	 * The obligatory main method that creates
     * an instance of our class and starts it running
     * 
     * @param args	The list of parameters this program might use (ignored)
     */
    public static void main(String[] args) {
    	
        Game gct = new Game();
        gct.init();
        
        // Start in windowed mode with the given screen height and width
        gct.run(false,screenHeight,screenWidth);
    }   


    /**
     * Initialise the class, e.g. set up variables, load images,
     * create animations, register event handlers.
     */
    public void init()
    {          
        Sprite s;	// Temporary reference to a sprite

        // Load the tile map and print it out so we can check it is valid
        tmap.loadMap(String.format("maps/%s", level), "map.txt");
        
        setSize(tmap.getPixelWidth()/4, tmap.getPixelHeight());
        setVisible(true);
        
        // Load images for welcome screen/win screen/selection screen
        bgImage = loadImage("images/welcome-screen/bg.jpg");
        selectBg = loadImage("images/welcome-screen/selectBg.PNG");
        winBg = loadImage("images/welcome-screen/wonBg.PNG");
        playBtn = loadImage("images/welcome-screen/playBtn.PNG");
        nextBtn = loadImage("images/welcome-screen/nextBtn.PNG");
        controlsBtn = loadImage("images/welcome-screen/controlsBtn.PNG");
        controlsPop = loadImage("images/welcome-screen/controls.PNG");
        forestIcon = loadImage("images/welcome-screen/forestIcon.PNG");
        darkforestIcon = loadImage("images/welcome-screen/darkforestIcon.PNG");
        lockedIcon = loadImage("images/welcome-screen/lockedIcon.PNG");
        playersIcon = loadImage("images/welcome-screen/playersIcon.PNG");
        Animation animPlayer1 = new Animation();
        animPlayer1.loadAnimationFromSheet("images/girl/idleBig.png/", 6, 1, 120);
        previewGirl = new Sprite(animPlayer1);
        Animation animPlayer2 = new Animation();
        animPlayer2.loadAnimationFromSheet("images/boy/idleBig.png/", 6, 1, 120);
        previewBoy = new Sprite(animPlayer2);
        
        // Load the 3 background layers
        backgrounds.add(loadImage(String.format("images/game-world/%s/back.jpg", level)) );
        backgrounds.add(loadImage(String.format("images/game-world/%s/mid.png", level)) );
        backgrounds.add(loadImage(String.format("images/game-world/%s/fore.png", level)) );

        
        // Animation for player landing
        landing = new Animation();
        landing.loadAnimationFromSheet(String.format("images/%s/idle.png", character), 6, 1, 120);
        //Animation for player running right
        rAnim = new Animation();
        rAnim.loadAnimationFromSheet(String.format("images/%s/runR.png", character), 8, 1, 120);
        //Animation for player running left
        lAnim = new Animation();
        lAnim.loadAnimationFromSheet(String.format("images/%s/runL.png", character), 8, 1, 120);
        //Animation for getting hurt
        hAnim = new Animation();
        hAnim.loadAnimationFromSheet(String.format("images/%s/hurt.png", character), 4, 1, 120);
        //Animation for player dying
        dAnim = new Animation();
        dAnim.loadAnimationFromSheet(String.format("images/%s/dead.png", character), 11, 1, 120);
        
        
        //Animation for player jumping
        jAnim = new Animation();
        if(character.equals("girl"))
        	jAnim.loadAnimationFromSheet(String.format("images/%s/jump.png", character), 8, 1, 120);
        else
        	jAnim.loadAnimationFromSheet(String.format("images/%s/jump.png", character), 3, 1, 180);
        //Animation for player attacking
        aAnim = new Animation();
        if(character.equals("girl"))
        	aAnim.loadAnimationFromSheet(String.format("images/%s/attack.png", character), 12, 1, 120);
        else
        	aAnim.loadAnimationFromSheet(String.format("images/%s/attack.png", character), 4, 1, 180);
        
        // Add sprites to playerModes array
        playerModes.add(new Sprite(landing));
        playerModes.add(new Sprite(rAnim));
        playerModes.add(new Sprite(lAnim));
        playerModes.add(new Sprite(jAnim));
        playerModes.add(new Sprite(aAnim));
        playerModes.add(new Sprite(hAnim));
        playerModes.add(new Sprite(dAnim));
        
        // Initialise the player with an animation of landing
        player = playerModes.get(0);
        
        // Load a single cloud animation
        Animation ca = new Animation();
        ca.addFrame(loadImage("images/cloud.png"), 1000);
        // Create 3 clouds at random positions off the screen to the right
        for (int c=0; c<3; c++)
        {
        	s = new Sprite(ca);
        	s.setX(screenHeight + (int)(Math.random()*200.0f));
        	s.setY(30 + (int)(Math.random()*150.0f));
        	s.setVelocityX(-0.02f);
        	s.show();
        	clouds.add(s);
        }
        
        // Load a single enemy animation (for normal and hurt anim)
        ba = new Animation();
        ba.loadAnimationFromSheet("images/enemies/forest/enemy.png", 4, 1, 120);        
        bh = new Animation();
        bh.loadAnimationFromSheet("images/enemies/forest/enemyHit.png", 4, 1, 150);
        
        // Set the enemies
        setEnemies(enemies);
		
        System.out.println(tmap);        
        addKeyListener(this);
    }   
    
    /***
     * Load the game graphics that are needed for both levels
     */
    public void loadGameGraphics() 
    {   	
        // Load the tile map and print it out so we can check it is valid
        tmap.loadMap(String.format("maps/%s", level), "map.txt");       
        setSize(tmap.getPixelWidth()/4, tmap.getPixelHeight());
        setVisible(true);
    	
    	// Load the background
        backgrounds.clear();
        backgrounds.add(loadImage(String.format("images/game-world/%s/back.jpg", level)) );
        backgrounds.add(loadImage(String.format("images/game-world/%s/mid.png", level)) );
        backgrounds.add(loadImage(String.format("images/game-world/%s/fore.png", level)) );

        
        // Animation for player landing
        landing = new Animation();
        landing.loadAnimationFromSheet(String.format("images/%s/idle.png", character), 6, 1, 120);
        //Animation for player running right
        rAnim = new Animation();
        //rAnim.loadAnimationFromSheet("images/character/Run-Sheet.png", 8, 1, 120);
        rAnim.loadAnimationFromSheet(String.format("images/%s/runR.png", character), 8, 1, 120);
        //Animation for player running left
        lAnim = new Animation();
        lAnim.loadAnimationFromSheet(String.format("images/%s/runL.png", character), 8, 1, 120);
        //Animation for getting hurt
        hAnim = new Animation();
        hAnim.loadAnimationFromSheet(String.format("images/%s/hurt.png", character), 4, 1, 120);
        //Animation for player dying
        dAnim = new Animation();
        dAnim.loadAnimationFromSheet(String.format("images/%s/dead.png", character), 11, 1, 120);
        
        
        //Animation for player jumping
        jAnim = new Animation();
        if(character.equals("girl"))
        	jAnim.loadAnimationFromSheet(String.format("images/%s/jump.png", character), 8, 1, 120);
        else
        	jAnim.loadAnimationFromSheet(String.format("images/%s/jump.png", character), 3, 1, 180);
        //Animation for player attacking
        aAnim = new Animation();
        if(character.equals("girl"))
        	aAnim.loadAnimationFromSheet(String.format("images/%s/attack.png", character), 12, 1, 120);
        else
        	aAnim.loadAnimationFromSheet(String.format("images/%s/attack.png", character), 4, 1, 180);
        
        // Add sprites to playerModes array
        playerModes.set(0, new Sprite(landing));
        playerModes.set(1, new Sprite(rAnim));
        playerModes.set(2, new Sprite(lAnim));
        playerModes.set(3, new Sprite(jAnim));
        playerModes.set(4, new Sprite(aAnim));
        playerModes.set(5, new Sprite(hAnim));
        playerModes.set(6, new Sprite(dAnim));
        
        
        // Initialise the player with an animation of landing
        player = playerModes.get(0);
                
        // Add enemies
        // Load a single enemy animation
        enemies.clear();
        int frameNum = 4;
        if(level.equals("darkforest"))
        	frameNum = 6;
        
        ba = new Animation();
        ba.loadAnimationFromSheet(String.format("images/enemies/%s/enemy.png", level), frameNum, 1, 120);
        ba2 = new Animation();
        ba2.loadAnimationFromSheet(String.format("images/enemies/%s/enemyR.png", level), frameNum, 1, 120);       	
        
        bh = new Animation();
        bh.loadAnimationFromSheet(String.format("images/enemies/%s/enemyHit.png", level), 4, 1, 150);
        bh2 = new Animation();
        bh2.loadAnimationFromSheet(String.format("images/enemies/%s/enemyHit.png", level), 4, 1, 150);
        
        // Initialise the game
        setEnemies(enemies);  		
        System.out.println(tmap);       
        initialiseGame();

    }

    /**
     * Method to initialise the game (set player, start MIDI track)
     */
    public void initialiseGame()
    {        
    	total = 0;
    	health = 500;
    	
        player.setPosition(100,470);
        player.setVelocity(0,0);
        player.show();
        
        if (level.equals("forest") && !inWelcomeScreen) {
        	midiPlayer = new PlayMIDI("sounds/ff1town.mid", 1, true, false, true, false);
        	midiPlayer.start();
        }
        else if (level.equals("darkforest") && !inWelcomeScreen) {
        	midiPlayer = new PlayMIDI("sounds/ff1town.mid", 1.5f, false, true, true, true);
        	midiPlayer.start();
        }
    }
    
    /***
     * Restart game in case player dies
     */
    public void restartGame() {
    	  	
    	// Re-set the tilemap to re-place all diamonds
        tmap.loadMap(String.format("maps/%s", level), "map.txt");   	
        initialiseGame();
        
        // Reset enemies
        enemies.clear();
        enemyHurt.clear();
        setEnemies(enemies);
        
        // Reset sound effect flags
        deadSoundPlayed = false;
        hitSoundPlayed = false;
        
    }
    
   /***
    * Create enemy computer-controlled sprites 
    * and place them in position.
    * Create 4 enemies for level 1 and 5 for level 2
    * 
    * Set speed to be in opposite direction of player sprite
    * 
    * @param enemy The arraylist of enemy sprites
    */
   public void setEnemies(ArrayList<Sprite> enemy) {
	   
	   // Temporary reference to a sprite
	   Sprite s;	
	   
	   // Add bees for level 1
	   if (level.equals("forest")) {
		   
		   for (int b=0; b<5; b++) {
		       	s = new Sprite(ba);
		       	enemy.add(s);
		       	enemyHurt.add(1);
			   }
		   
		   enemy.get(0).setPosition(300, 490);
		   enemy.get(1).setPosition(1000, 260);
		   enemy.get(2).setPosition(900, 490);
		   enemy.get(3).setPosition(1700, 359);
		   enemy.get(4).setPosition(3000, 380);
	   }
	   
	   // Add boar for level 2
	   else if (level.equals("darkforest")) {
		   
		   for (int b=0; b<6; b++) {
		       	s = new Sprite(ba);
		       	enemy.add(s);
		       	enemyHurt.add(1);
			   }
		   
		   enemy.get(0).setPosition(300, 490);
		   enemy.get(1).setPosition(1000, 260);
		   enemy.get(2).setPosition(1800, 490);
		   enemy.get(3).setPosition(1700, 359);
		   enemy.get(4).setPosition(2000, 200);
		   enemy.get(5).setPosition(2400, 200);
	   }
	   
	   // Set velocity direction
	   for (Sprite sp : enemy) {
		   sp.setVelocityX(-enemySpeed);
		   sp.show();
	   }
   }   
    
    /**
     * Draw the current state of the game depending on what screen 
     * the user is on currently. Note the use of debugging
     * output that is drawn directly to the game screen.
     */
    public void draw(Graphics2D g)
    {
        g.setColor(Color.white);
        g.fillRect(0, 0, getWidth(), getHeight());
        
        // Draw welcome screen if user is on it
        if (inWelcomeScreen) {
        	g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), null);
        	g.drawImage(playBtn, 420, 360, null);
        	g.drawImage(controlsBtn, 810, 120, null);
        	
        	//draw image of player
            previewGirl.setOffsets(340, 410);
            previewGirl.draw(g);
            
            //draw bird
            previewBoy.setOffsets(630,410);
            previewBoy.draw(g);
            
            //draw controls pop up if button clicked
            if(inControlsScreen) {
            	g.drawImage(controlsPop, 250, 150, null);
            }
        }
        // Draw 'you win' screen if user wins a level
        else if (inWinScreen) {
        	g.drawImage(winBg, 0, 0, getWidth(), getHeight(), null);
        	g.drawImage(nextBtn, 420, 360, null);
        	
        	// Show final score, health, and status information
            String msgS = String.format("Score: %d", total);
            String msgH = String.format("Health: %d", health/50);
            
            g.setColor(Color.white);
            g.setFont(new Font("Calibri", Font.PLAIN, 30)); 
            g.drawString(msgS, getWidth() - 550, 460);
            g.drawString(msgH, getWidth() - 550, 490);
        }
        // Draw selection screen if user is choosing player/level
        else if (inSelectionScreen) {
        	g.drawImage(selectBg, 0, 0, getWidth(), getHeight(), null);       	
        	g.drawImage(playersIcon, 170, 250, null);
        	g.drawImage(nextBtn, 420, 450, null);        	
        	g.drawImage(forestIcon, 580, 280, null);
        	
        	// Draw second level icon if first level is completed
        	if (levelUnlocked) {
        		g.drawImage(darkforestIcon, 750, 280, null);
        	}
        	else {
        		g.drawImage(lockedIcon, 750, 280, null);
        	}
        	
        	// If no selection has been made by user
        	if(noSelection) {
        		// Display message
                String msg = "You must select a player and a level.";
                
                g.setFont(new Font("Calibri", Font.PLAIN, 15)); 
                g.setColor(Color.WHITE);
                g.drawString(msg, 150, 480);
        	}

        }
        // If player is in the game screen
        else {
	        // Draw backgrounds in order
	        // First the farthest background
	        g.drawImage(backgrounds.get(0), fX1, 0, getWidth(), getHeight(), null);
	        g.drawImage(backgrounds.get(0), fX2, 0, getWidth(), getHeight(), null);
	        
	        // Then the mid background
	        g.drawImage(backgrounds.get(1), mX1, 0, getWidth(), getHeight(), null);
	        g.drawImage(backgrounds.get(1), mX2, 0, getWidth(), getHeight(), null);
	        
	        // Lastly the closest background
	        g.drawImage(backgrounds.get(2), cX1, 0, getWidth(), getHeight(), null);
	        g.drawImage(backgrounds.get(2), cX2, 0, getWidth(), getHeight(), null);
	        
	        int xo = -(int)player.getX() + 80;
	        int yo = -(int)player.getY() + 500;
	        
	        // Apply offsets to sprites then draw them
	        for (Sprite s: clouds)
	        {
	        	s.setOffsets(xo,yo);
	        	s.draw(g);
	        }
	        for (Sprite s: enemies)
	        {
	        	s.setOffsets(xo,yo);
	        	//s.setScale(-1, 1);
	        	if (enemyR) {
	        		s.drawTransformed(g);
	        	}
	        	else {
	        		s.draw(g);
	        	}
	        	enemyR = false;
	        	if(debug)
	        		s.drawBoundingCircle(g);
	        }
	
	    	// Shift the view in order to see where the player is. To do this, adjust the offset so that
	        // it is relative to the player's position along with a shift
	        
	        // Apply offsets to tile map and draw  it
	        tmap.draw(g,xo,yo); 
	        
	        // Apply offsets to player and draw 
	        player.setOffsets(xo, yo);
	        player.draw(g);	                
	        
	        // Show score, health, and status information
	        String msgS = String.format("Score: %d", total);
	        String msgH = String.format("Health: %d", health/50);
	        g.setFont(new Font("Calibri", Font.PLAIN, 15));
	        g.setColor(Color.darkGray);
	        g.drawString(msgS, getWidth() - 120, 50);
	        g.drawString(msgH, getWidth() - 120, 70);
	                
	        // When debug mode is on:
	        if (debug)
	        {
	        	// When in debug mode, display additional messages 
	        	// and show bounding boxes around sprites and tiles
	            tmap.drawBorder(g, xo, yo, Color.black);
	            g.setFont(new Font("Calibri", Font.PLAIN, 15));
	            g.setColor(Color.red);
	        	player.drawBoundingBox(g);
	        
	        	g.drawString(String.format("Player: %.0f,%.0f", player.getX(),player.getY()),
	        								getWidth() - 120, 90);
	        	
	        	drawCollidedTiles(g, tmap, xo, yo);
	        	
	        	String msgL = String.format("enemies: %d%d%d%d%d", enemyHurt.get(0),  enemyHurt.get(1), enemyHurt.get(2), enemyHurt.get(3), enemyHurt.get(4));
	        	g.drawString(msgL, getWidth() - 120, 110);
	        }
        }
    }    
    
    /***
     * For testing purposes, draw rectangle around collided sprites
     * 
     * @param g	
     * @param map
     * @param xOffset
     * @param yOffset
     */
    public void drawCollidedTiles(Graphics2D g, TileMap map, int xOffset, int yOffset)
    {
		if (collidedTiles.size() > 0)
		{	
			int tileWidth = map.getTileWidth();
			int tileHeight = map.getTileHeight();
			
			g.setColor(Color.blue);
			for (Tile t : collidedTiles)
			{
				g.drawRect(t.getXC()+xOffset, t.getYC()+yOffset, tileWidth, tileHeight);
			}
		}
    }
	
    
    /**
     * Update any sprites and check for collisions
     * 
     * @param elapsed The elapsed time between this call and the previous call of elapsed
     */    
    public void update(long elapsed)
    {
    	if (!inWinScreen && !inWelcomeScreen && !inSelectionScreen) {
	    	// Check the status of gravity
	    	float grav;
	    	if (!gravBool) 
	    		grav = 0;
	    	else
	    		grav = gravity;
	    	
		    // Make adjustments to the speed of the sprite due to gravity
		    player.setVelocityY(player.getVelocityY()+(grav*elapsed));
	        	    	    	
	       	player.setAnimationSpeed(1.0f);
	       	
	       	float posX = player.getX();
	       	float posY = player.getY();
	       		       	
	       	// Handle player movement triggered from Key Listener events 
	       	if (runRight && !collidedRight && !hurt && !dead) {
	       		collidedLeft = false;
	       		hitSoundPlayed = false;
	       		player = playerModes.get(2);
	       		player.setPosition(posX, posY);
	       		player.setVelocityX(moveSpeed);
	       		parallax(true);
	       	}
	       	
	       	else if (runLeft && !collidedLeft && !hurt && !dead)  {
	       		collidedRight = false;
	       		hitSoundPlayed = false;
	       		player = playerModes.get(1);
	       		player.setPosition(posX, posY);
	       		player.setVelocityX(-moveSpeed);
	       		parallax(false);
	       	}       	
	       	else if (jump && !collidedTop && !hurt && !dead) {
	       		hitSoundPlayed = false;
	       		player = playerModes.get(3);
	       		player.setPosition(posX, posY);
	       		player.setVelocityY(up);
	       	}	       	
	       	else if (attack && !dead && !runLeft && !runRight) {
	       		hurt = false;
	       		player = playerModes.get(4);
	       		player.setPosition(posX, posY);
	       	}
	       	else if (hurt && !dead) {
	       		player = playerModes.get(5);
	       		player.setPosition(posX, posY);
	       		player.stop();
	       		if (player.getAnimation().hasLooped()) {
	       			hurt=false;
	       		}
	       	}
	       	else if (dead) {
	       		hurt = false;
	       		player = playerModes.get(6);
	       		player.setPosition(posX, posY);
	       		player.stop();
	       		if (player.getAnimation().hasLooped()) {
	       			dead=false;
	       			restartGame();
	       			dAnim.start();
	       		}
	       	}
	       	else {
	       		player = playerModes.get(0);
	       		player.setPosition(posX, posY);
	       		player.setVelocityX(0);
	       	}
	       		       		       		
	        // Update clouds
	       	for (Sprite s: clouds)
	       		s.update(elapsed);
	       	
	       	// Update enemies
	       	for (Sprite s: enemies) {
	       		
	       		float x = s.getX(); float y = s.getY();
	       		int in = enemies.indexOf(s);
	       		
	       		// Check for collision between tilemap and enemies 
	       		checkEnemyCollision(s, tmap);
	       		
	       		// Check for collision between player and enemies
	            if (boundingBoxCollision(player,s))
	            	enemyCollided(s, in);
	            else if(boundingCircleCollision(player,s))
	            	enemyCollided(s, in);
	            
	            // Update the enemy sprites
	            s.update(elapsed);
	            
	            // Update animation if player attacks enemy
	           	if (enemyHurt.get(in) == 0) {
	           		s.setAnimation(bh);
	           		s.setPosition(x, y);
	           		s.stop();
	           		
	           		if (s.getAnimation().hasLooped()) {
	           			deactivateEnemy(s);
	           			s.getAnimation().start();              	
	           		}
	           		
	           	}
	       	}
	       	       	
	        // Now update the sprites animation and position
	        player.update(elapsed);
	       
	        // Then check for any collisions that may have occurred
	        handleScreenEdge(player, tmap, elapsed);
	        checkTileCollision(player, tmap);
	        
	        // check if player has health remaining
	        checkHealth();
    	}
    	
       	if (inWelcomeScreen) {
	       	// Update the character previews
	       	previewGirl.update(elapsed);
	       	previewBoy.update(elapsed);
       	}
    }
    
    
    /**
     * Checks and handles collisions with the edge of the screen. Note that most of this is
     * actually handled through tile maps, this is used as a secondary measure.
     * 
     * @param s			The Sprite to check collisions for
     * @param tmap		The tile map to check 
     * @param elapsed	How much time has gone by since the last call
     */
    public void handleScreenEdge(Sprite s, TileMap tmap, long elapsed)
    {
    	// This method just checks if the sprite has gone off the bottom screen.  	
    	float differenceX = s.getX() + s.getWidth() - (tmap.getPixelWidth());
        if (differenceX > 0)
        {
        	// Put the player back on the map according to how far over it was
        	s.setX(tmap.getPixelWidth() - s.getWidth() - (int)(differenceX)); 
        	// and make it stop
        	s.stop();
        }
        
        float differenceY = s.getY() + s.getHeight() - (tmap.getPixelHeight());
        if (differenceY > 0)
        {
        	// Put the player back on the map according to how far over it was
        	s.setY(tmap.getPixelHeight() - s.getHeight() - (int)(differenceY));        	
        	// and make it stop
        	s.stop();
        }
    }
    
    
    /***
     * Moves background image layers with a parallax effect
     * according to the direction of the sprite movement.
     * 
     * @param goLeft	Whether the Sprite is moving left or not
     */
    public void parallax(boolean goLeft) {
    	
    	// Update background positions based on the desired speed 	
    	if (goLeft) {
    		///farthest background layer
	        fX1 -= 1;  fX2 -= 1;
	        //closest background layer
	        mX1 -= 2;  mX2 -= 2;
	        //closest background layer
	        cX1 -= 3;  cX2 -= 3;
	        
	        // Check if either of the background images have moved off the screen and reset position
	        if (fX1 <= -screenWidth) {fX1 = screenWidth; }
	        if (fX2 <= -screenWidth) {fX2 = screenWidth; }
	        
	        // Repeat for other layers
	        if (mX1 <= -screenWidth) {mX1 = screenWidth; }
	        if (mX2 <= -screenWidth) {mX2 = screenWidth; }
	        
	        if (cX1 <= -screenWidth) {cX1 = screenWidth; }
	        if (cX2 <= -screenWidth) {cX2 = screenWidth; }
        }
    	else {
    		fX1 += 1;  fX2 += 1;
    		mX1 += 2;  mX2 += 2;
            cX1 += 3;  cX2 += 3;
            
            // Check if either of the background images have moved off the screen and reset position
            if (fX1 >= screenWidth) {fX1 = -screenWidth; }
            if (fX2 >= screenWidth) {fX2 = -screenWidth; }
            
            // Repeat for other layers
            if (mX1 >= screenWidth) {mX1 = -screenWidth; }
            if (mX2 >= screenWidth) {mX2 = -screenWidth; }   
            
            if (cX1 >= screenWidth) {cX1 = -screenWidth; }
            if (cX2 >= screenWidth) {cX2 = -screenWidth; }
    	}

    }   

    /** Method to properly detect  bounding box collision between sprites s1 and s2.
     * 
     * @param s1	The first sprite colliding
     * @param s2	The second sprite colliding
     * @return		true if a collision may have occurred, false if it has not.
     */
    public boolean boundingBoxCollision(Sprite s1, Sprite s2)
    {
    	return ((s1.getX() + s1.getImage().getWidth(null) > s2.getX()) &&
    		    (s1.getX() < (s2.getX() + s2.getImage().getWidth(null))) &&
    		    ((s1.getY() + s1.getImage().getHeight(null) > s2.getY()) &&
    		    (s1.getY() < s2.getY() + s2.getImage().getHeight(null))));  	
    }
    
    /**
     * Method to properly detect bounding circle collision between sprites s1 and s2.
     * @param s1	The first sprite colliding
     * @param s2	The second sprite colliding
     * @return	    true if a collision may have occurred, false if it has not.
     */
    public boolean boundingCircleCollision(Sprite s1, Sprite s2) {
        // Calculate the center coordinates and radius of the circles
        double s1CenterX = s1.getX() + s1.getImage().getWidth(null) / 2.0;
        double s1CenterY = s1.getY() + s1.getImage().getHeight(null) / 2.0;
        double s1Radius = Math.min(s1.getImage().getWidth(null), s1.getImage().getHeight(null)) / 2.0;

        double s2CenterX = s2.getX() + s2.getImage().getWidth(null) / 2.0;
        double s2CenterY = s2.getY() + s2.getImage().getHeight(null) / 2.0;
        double s2Radius = Math.min(s2.getImage().getWidth(null), s2.getImage().getHeight(null)) / 2.0;

        // Calculate the distance between the centers of the circles
        double distance = Math.sqrt(Math.pow(s2CenterX - s1CenterX, 2) + Math.pow(s2CenterY - s1CenterY, 2));

        // Check if the distance is less than or equal to the sum of the radius
        return distance <= (s1Radius + s2Radius);
    }
        
    /**
     * Check and handles collisions with a tile map for the
     * given sprite 's'. 
     * 
     * @param s			The Sprite to check collisions for
     * @param tmap		The tile map to check 
     */
    public void checkTileCollision(Sprite s, TileMap tmap)
    {
    	// Empty out our current set of collided tiles
    	collidedTiles.clear();
    	
    	// Take a note of a sprite's current position
    	float sx = s.getX();
    	float sy = s.getY();
    	
    	// Find out how wide and how tall a tile is
    	float tileWidth = tmap.getTileWidth();
    	float tileHeight = tmap.getTileHeight();  	
    	
    	// Divide the sprites x coordinate by the width of a tile, to get
    	// the number of tiles across the x and y axis that the sprite is positioned at 
    	int	xtileTL = (int)((sx) / tileWidth);
    	int ytileTL = (int)((sy) / tileHeight);
    	
    	// For the top right
    	int xtileTR = (int)((sx + s.getWidth()) / tileWidth);
    	int ytileTR = (int)((sy ) / tileHeight);
    	
    	// For the bottom left
    	int xtileBL = (int)(((sx) / tileWidth));
    	int ytileBL = (int)((sy + s.getHeight())/ tileHeight);
    	
    	// For the bottom right
    	int xtileBR = (int)(((sx) + s.getWidth()) / tileWidth);
     	int ytileBR = (int)((sy + s.getHeight()) / tileHeight); 	
    	
    	// For the center
    	int xtileCenter = (int) ((sx + s.getWidth() / 2) / tileWidth);
    	int ytileCenter = (int) ((sy + s.getHeight() / 2) / tileHeight);
    	
    	// For the right side
    	int xtileRight = (int)((sx + s.getWidth()) / tileWidth);

    	// Define the range for the loop to exclude the bottom 1 point
    	int startY = ytileTL;
    	int endY = ytileBL - 1; 
    	
    	// For the left side
    	int xtileLeft = (int)(sx / tileWidth);

    	// Define the range for the loop to exclude the bottom 1 point
    	int startYLeft = ytileTL;
    	int endYLeft = ytileBL - 1;  	
     	
    	// What tile character is at the directions of the sprite
    	Tile tl = tmap.getTile(xtileTL, ytileTL);
    	Tile tr = tmap.getTile(xtileTR, ytileTR);
    	Tile bl = tmap.getTile(xtileBL, ytileBL);
    	Tile br = tmap.getTile(xtileBR, ytileBR);
    	Tile centerTile = tmap.getTile(xtileCenter, ytileCenter);
    	
    	// Add all the 'walkable surface' tiles in one array to avoid repetition
    	ArrayList<Character> walkable = new ArrayList<>();
    	walkable.add('p'); walkable.add('h'); walkable.add('j');
    	walkable.add('k'); walkable.add('w'); walkable.add('x');
    	walkable.add('y'); walkable.add('z');
    	
    	// Add all the tiles that the player should go straight through
    	ArrayList<Character> ignore = new ArrayList<>();
    	ignore.add('g'); ignore.add('l'); 
    	ignore.add('d'); ignore.add('c');   	

    	// Check for collisions on the right side
    	for (int y = startY; y <= endY; y++) {
    	    Tile rightTile = tmap.getTile(xtileRight, y);

    	    // Check if the tile on the right side is not walkable
    	    if (rightTile != null && rightTile.getCharacter()!='.' && !ignore.contains(rightTile.getCharacter())) {
    	        collidedRight = true;
    	        collidedTiles.add(rightTile);
    	    }
    	}
    	// Check for collisions on the left side
    	for (int y = startYLeft; y <= endYLeft; y++) {
    	    Tile leftTile = tmap.getTile(xtileLeft, y);

    	    // Check if the tile on the right side is not walkable
    	    if (leftTile != null && leftTile.getCharacter()!='.' && !ignore.contains(leftTile.getCharacter())) {
    	        collidedLeft = true;
    	        collidedTiles.add(leftTile);
    	    }
    	}
    	
    	// Handle collisions with bottom tiles
    	ArrayList<Tile> bottomTiles = new ArrayList<Tile>();
    	bottomTiles.add(bl); bottomTiles.add(br);
    	
    	for (Tile t : bottomTiles) {
    		// If player is standing atop land tiles at either direction, turn gravity off
    		if(t!=null && (walkable.contains(t.getCharacter()))) {   			
         		gravBool = false;
        		s.stop();
        		collidedTiles.add(t);
        	}
    		
    		// Check if player is touching vertical obstruction on either side and stop it if yes
         	if (t != null && t.getCharacter()!='.'&& (!ignore.contains(t.getCharacter())) && (!walkable.contains(t.getCharacter())) ) {
         		
         		if (t.equals(bl))
         			collidedLeft = true;
         		if (t.equals(br))
         			collidedRight = true;
         		collidedTiles.add(t);
         	}
         	        	
         	// If the player is touching the poison pool, kill them
         	if (level.equals("darkforest")) {
         		if (t != null &&  t.getCharacter()=='m' && !deadSoundPlayed) {
         			dead = true;
    	       		Sound s_d = new Sound("sounds/deadSound.wav"); 
    				s_d.start();
    				deadSoundPlayed = true;
    				midiPlayer.stopMIDI();
         		}
         	}
    	}   	
     	
     	// If space below player is empty at both sides, restart gravity
     	if ( (bl != null && (bl.getCharacter() == '.' || (ignore.contains(bl.getCharacter())))) && 
     			(br != null && (br.getCharacter() == '.' || (ignore.contains(br.getCharacter())))) ) {
     		gravBool = true;
     	}
   	
		// Check if player is touching horizontal obstruction on either top side and stop it if yes
     	ArrayList<Tile> topTiles = new ArrayList<Tile>();
    	topTiles.add(tl); topTiles.add(tr); 
    	
    	for (Tile t : topTiles) {
         	if (t != null && t.getCharacter()!='.' && (!ignore.contains(t.getCharacter()))) {
         		collidedTop = true;
         		if (t.equals(tl))
         			collidedLeft = true;
         		if (t.equals(tr))
         			collidedRight = true;
         		//s.setVelocityY(-s.getVelocityY()*2.0f);
         		collidedTiles.add(t);      		
         	}
    	}  	   	
    	
       	// Handle collisions with diamonds by collecting them
       	if (centerTile!= null && (centerTile.getCharacter()=='d' || centerTile.getCharacter()=='c')) {
       		
       		if(centerTile.getCharacter()=='c') {
       			// End game if chest unlocked
       			midiPlayer.stopMIDI();
       			// Play filtered sound for FADE IN music
       			Sound s_w = new Sound("sounds/winSound.wav", true);
       			s_w.start();
       			levelUnlocked = true;
       			inWinScreen = true;
       		}
       		else {
       			Sound s_d = new Sound("sounds/diamondSound.wav"); 
				s_d.start();
       			// Add to score if it's a diamond
       			total++;	
       		}	
       		
       		//	Replace tile to remove diamond/chest
        	int xTile = (int) (centerTile.getXC() / tileWidth);
        	int yTile = (int) (centerTile.getYC()/ tileHeight);
       		collidedTiles.add(centerTile);
       		
       		tmap.setTileChar('.', xTile, yTile);	
         }    
    }
    
    
    /**
     * Check if the computer controlled enemy sprites
     * are colliding with the tilemap and handle accordingly
     * 
     * @param s			The enemy sprite 
     * @param tmap		The tilemap
     */
    public void checkEnemyCollision(Sprite s, TileMap tmap) {
    	
    	// Take a note of a sprite's current position
    	float sx = s.getX();
    	float sy = s.getY();
    	
    	// Find out how wide and how tall a tile is
    	float tileWidth = tmap.getTileWidth();
    	float tileHeight = tmap.getTileHeight();
    	
    	// Divide the sprites x coordinate by the width of a tile, to get
    	// the number of tiles across the x and y axis that the sprite is positioned at 
    	int	xtileTL = (int)((sx) / tileWidth);
    	int ytileTL = (int)((sy) / tileHeight);
    	
    	// For the top right
    	int xtileTR = (int)((sx + s.getWidth()) / tileWidth);
    	int ytileTR = (int)((sy ) / tileHeight);
    	
    	// For the bottom left
    	int xtileBL = (int)(((sx) / tileWidth));
    	int ytileBL = (int)((sy + s.getHeight())/ tileHeight);
    	
    	// For the bottom right
    	int xtileBR = (int)(((sx) + s.getWidth()) / tileWidth);
     	int ytileBR = (int)((sy + s.getHeight()) / tileHeight);
    	
    	// What tile character is at the directions of the sprite
    	Tile tl = tmap.getTile(xtileTL, ytileTL);
    	Tile tr = tmap.getTile(xtileTR, ytileTR);
    	Tile bl = tmap.getTile(xtileBL, ytileBL);
    	Tile br = tmap.getTile(xtileBR, ytileBR);
    	
    	ArrayList<Tile> leftTiles = new ArrayList<Tile>();
    	ArrayList<Tile> rightTiles = new ArrayList<Tile>();
    	leftTiles.add(tl); leftTiles.add(bl);
    	rightTiles.add(tr); rightTiles.add(br);
    	
    	for (Tile t : leftTiles) {
        	if (t!= null && t.getCharacter()!='d' && t.getCharacter()!='.') {
        		enemyR = true;
        		s.setVelocityX(enemySpeed);
        	}        
    	}
    	for (Tile t : rightTiles) {
        	if ( t!= null && t.getCharacter()!='d' && t.getCharacter()!='.') {
        		enemyR = true;
        		s.setVelocityX(-enemySpeed);       		
        	}
    	}   	  	
    }    
    
    /***
     * Check to see the health status
     * and kill player if health at zero.
     * Also stop the midi track and adjust all boolean flags
     */
    public void checkHealth() {
    	if(health/50 == 0) {
    		if (!deadSoundPlayed) {
	       		Sound s_d = new Sound("sounds/deadSound.wav"); 
				s_d.start();
				deadSoundPlayed = true;
				midiPlayer.stopMIDI();
    		}
    		dead = true;
    	}
    }
    
    /***
     * Handle collision of a enemy with player
     * 
     * @param s 		The enemy sprite 
     */
    public void enemyCollided(Sprite s, int i) {
    	
    	if (enemyHurt.get(enemies.indexOf(s)) == 1) {
	       	// If player attacks enemy
	       	if (attack && !dead && !runLeft && !runRight) {
	       		enemyHurt.set(i, 0);	       	
	   		}
	       	// If player does not attack enemy
	       	else {
	       		if (!hitSoundPlayed) {
		        	Sound s_h = new Sound("sounds/hitSound.wav"); 
					s_h.start();
					hitSoundPlayed = true;
	       		}
	       		// Reduce health as player is attacked
	       		health--;
	        	hurt = true;
	       	}
    	}
    }  

    /**
     * Kill enemy if player attacks it by stopping and hiding it.
     * 
     * @param s			The enemy to be deactivated
     */
    public void deactivateEnemy(Sprite s) {
    	s.stop();
    	s.hide();
    }    

    /**
     * Override of the keyPressed event defined in GameCore to catch our
     * own events
     * 
     *  @param e		The event that has been generated
     */
    @Override
    public void keyPressed(KeyEvent e) 
    { 
    	int key = e.getKeyCode();
    	
		switch (key)
		{
			case KeyEvent.VK_UP     : jump = true; break;
			case KeyEvent.VK_RIGHT  : runRight = true; break;
			case KeyEvent.VK_LEFT   : runLeft = true; break;
			case KeyEvent.VK_SPACE  : attack = true; 
						       		  Sound s_a = new Sound("sounds/attackSound.wav"); 
									  s_a.start();
									  break;
			case KeyEvent.VK_ESCAPE : stop(); break;
			case KeyEvent.VK_B 		: debug = !debug; break; // Flip the debug state
			default :  break;
		}    
    }    
    
    /**
     * Override of the keyReleased event defined in GameCore to catch our
     * own events
     * 
     * @param e			The event that has been generated
     */
    @Override
	public void keyReleased(KeyEvent e) { 

		int key = e.getKeyCode();

		switch (key)
		{
			case KeyEvent.VK_ESCAPE : break;
			case KeyEvent.VK_UP     : jump = false; collidedTop = false; break;
			case KeyEvent.VK_RIGHT  : runRight = false; collidedRight = false; break;
			case KeyEvent.VK_LEFT 	: runLeft = false;  collidedLeft = false; break;
			case KeyEvent.VK_SPACE  : attack = false; break;
			default :  break;
		}
	}
    
    /**
     * Override of the mouseMoved event defined in GameCore to catch our
     * own events
     * This method mainly acts as a detector for cursor having moved
     * inside a "button"
     * 
     * @param e			The event that has been generated
     */
    @Override
    public void mouseMoved(MouseEvent e) {
    	if (inWelcomeScreen) {
	        // Check if the mouse enters the next button boundaries
	        if (!inControlsScreen && ((e.getX() >= 425 && e.getX() <= 425 + 200 && e.getY() >= 360 && e.getY() <= 360 + 67) 
	        		|| (e.getX() >= 810 && e.getX() <= 810 + 100 && e.getY() >= 120 && e.getY() <= 120 + 60))
	        	){
	        	setCursor(new Cursor(Cursor.HAND_CURSOR));
	        }
	        // Check if mouse enters cross on controls pop-up
	        else if (inControlsScreen && 
		        	((e.getX() >= 680 && e.getX() <= 730 &&
		        	e.getY() >= 190 && e.getY() <= 230))) {
	        		setCursor(new Cursor(Cursor.HAND_CURSOR));
		     }
	        else {
	        	setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
	        }

    	}
    	
    	if (inWinScreen) {
	        // Check if the mouse enters the next button boundaries
	        if (e.getX() >= 425 && e.getX() <= 425 + 200 &&
	            e.getY() >= 360 && e.getY() <= 360 + 67) {
	        	setCursor(new Cursor(Cursor.HAND_CURSOR));
	        }
	        else {
	        	setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
	        }
    	}
    	
    	if (inSelectionScreen) {
    		if ((e.getX() >= 175 && e.getX() <= 175 + 105 && e.getY() >= 250 && e.getY() <= 250 + 165)	//girl
    				||	(e.getX() >= 290 && e.getX() <= 290 + 105 && e.getY() >= 250 && e.getY() <= 250 + 165) 	//boy 
    				||	(e.getX() >= 585 && e.getX() <= 585 + 110 && e.getY() >= 280 && e.getY() <= 280 + 110)	//forest
    				||	(e.getX() >= 755 && e.getX() <= 755 + 110 && e.getY() >= 280 && e.getY() <= 280 + 110 && levelUnlocked)	//darkforest
    				||	(e.getX() >= 425 && e.getX() <= 425 + 200 && e.getY() >= 450 && e.getY() <= 450 + 67)	//next
    		   ){
    	        	setCursor(new Cursor(Cursor.HAND_CURSOR));
    	        }
    	    else {
    	    	setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
    	    }
    	}
    }
	
    /**
     * Override of the mouseClicked event defined in GameCore to catch our
     * own events
     * This method maonly acts as a detector for "button" clicks 
     * in various screens in the game
     * 
     * @param e			The event that has been generated
     */
	@Override
    public void mouseClicked(MouseEvent e) {
    	Sound s_p = new Sound("sounds/paperSound.wav"); 
		if (inWelcomeScreen) {
			// Check if next button is being clicked
	        if ((e.getX() >= 425 && e.getX() <= 425 + 200 &&
	            e.getY() >= 360 && e.getY() <= 360 + 67)  && !inControlsScreen) {
				s_p.start();
	            inWelcomeScreen = false;
	            inSelectionScreen = true;
	        }
	        
	        // Check if the controls button is being clicked
	        if (e.getX() >= 810 && e.getX() <= 810 + 100 &&
	            e.getY() >= 120 && e.getY() <= 120 + 60) {
	        	s_p.start();
	        	inControlsScreen = true;
	        }
		}
		
        if (inControlsScreen && 
        	((e.getX() >= 680 && e.getX() <= 730 &&
	        e.getY() >= 190 && e.getY() <= 230))) {
        	s_p.start();
	        inControlsScreen = false;
	    }
		
		if (inWinScreen) {
	        // Check if next button is being clicked
	        if (e.getX() >= 425 && e.getX() <= 425 + 200 &&
	            e.getY() >= 360 && e.getY() <= 360 + 67) {
	        	s_p.start();
	            inWelcomeScreen = true;
	            inWinScreen = false;
	        	restartGame();
	        }
		}
				
		if (inSelectionScreen) {
			
			// If clicked on girl
			if (e.getX() >= 175 && e.getX() <= 175 + 105 
					&& e.getY() >= 250 && e.getY() <= 250 + 165) {
				s_p.start();
		        character = "girl";
		        charSelected = true;
		    }
			
			// If clicked on boy
			if (e.getX() >= 290 && e.getX() <= 290 + 105 
					&& e.getY() >= 250 && e.getY() <= 250 + 165) {
				s_p.start();
				character = "boy";
				charSelected = true;
			}
			
			// If clicked on level 1
			if (e.getX() >= 585 && e.getX() <= 585 + 110 
					&& e.getY() >= 280 && e.getY() <= 280 + 110) {
				s_p.start();
				level = "forest";
				levelSelected = true;
				
			}
			
			// If clicked on level 2
			if (e.getX() >= 755 && e.getX() <= 755 + 110 
					&& e.getY() >= 280 && e.getY() <= 280 + 110 && levelUnlocked) {
				s_p.start();
				level = "darkforest";
				levelSelected = true;
			}
			
			// If clicked on next
			if(e.getX() >= 425 && e.getX() <= 425 + 200 
					&& e.getY() >= 450 && e.getY() <= 450 + 67
					&& charSelected && levelSelected) {
				s_p.start();
				noSelection = false;
				loadGameGraphics();
				inSelectionScreen = false;
			}
			// If next is clicked without having selected player/level
			else if (e.getX() >= 425 && e.getX() <= 425 + 200 
					&& e.getY() >= 450 && e.getY() <= 450 + 67
					&& (!charSelected || !levelSelected) ) {
				noSelection = true;
			}			
		}
    }	
}
