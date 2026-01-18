/**
 * Avanti Hegde
 * AP CompSci A - Period 5
 * Lab2.java
 *
 * This lab has methods that manipulate images that are represented as 2D arrays of pixels. 
 * 
 * In this lab, I learned how to work with 2D arrays and further work with nested loops. I
 * also learned how to manipulate pixel color data, which I've never done before. Additionally,
 * I learned how to handle image input and output in java. I also learned applying basic image 
 * processing techniques like blur, edge detection, compress, etc...
 * 
 * Some things I found challenging was making sure that blur and crop handled edge pixels correctly,
 * but I was able to hand this with using if statements and &&'s. I also struggled with managing
 * multiple versions of images in popArt() while preserving color channels. I solved this by
 * calculating the row + column offsets for each quadrants and assigning only the desired channels for
 * each pixel. The last main challenge I faced was understanding how to map RGB values to less levels
 * for compress(). I solved this challenge by dividing each channel by 64 to determine its specific
 * bucket, and then multiplied by 64 to assign the new value.
 * 
 * Honor Pledge: I have neither given nor received any unauthorized aid on this assignment.
 */


//Required imports for this lab. Do not remove.
import java.io.*;
import java.awt.image.*;
import javax.imageio.*;
import javax.imageio.stream.*;
import java.util.Iterator;

/**
* Class to manipulate images as 2D arrays of pixels
* @author Avanti Hegde
* @version 1.0 (update version)
*/
public class Lab2
{
	/**
	* main method for your application
	* @param args for main method
	*/
	public static void main(String[] args)
	{
		System.out.println("Starter File for Lab1");
		//List of images that need to be processed
		String[] imageName = {"beach", "blueMotorcycle", "butterfly", "flower",
		"koala", "marilyn", "redMotorcycle", "swan"};
		
		// negate
		Pixel[][] butterfly = readImage("inputImages/butterfly.png");
		negate(butterfly);
		writeImage(butterfly, "newButterfly.png");

		// mirror
		Pixel[][] redMotorcycle = readImage("inputImages/redMotorcycle.png");
		mirror(redMotorcycle);
		writeImage(redMotorcycle, "newRedMotorcycle.png");

		// edge detection
		Pixel[][] swan = readImage("inputImages/swan.png");
		swan = edgeDetection(swan);
		writeImage(swan, "newSwan.png");

		// blur
		Pixel[][] blueMotorcycle = readImage("inputImages/blueMotorcycle.png");
		blueMotorcycle = blur(blueMotorcycle, 5);
		writeImage(blueMotorcycle, "newBlueMotorcycle.png");

		// crop
		Pixel[][] koala = readImage("inputImages/koala.png");
		koala = crop(koala, 200, 200, 300, 300);
		writeImage(koala, "newKoala.png");

		// pop art
		Pixel[][] marilyn = readImage("inputImages/marilyn.png");
		marilyn = popArt(marilyn);
		writeImage(marilyn, "newMarilyn.png");

		// compress
		Pixel[][] beach = readImage("inputImages/beach.png");
		compress(beach);
		writeImage(beach, "newBeach.png");

	}
	
	/**
	* Method to invert the colors in an image
	* @param image The 2D array of pixels
	*/
	public static void negate(Pixel[][] image)
	{
		// traverse the array
		for (int row = 0; row < image.length; row++) {
			for (int col = 0; col < image[row].length; col++) {
				// current pixel
				Pixel p = image[row][col];

				// invert the colors
				int r = 255 - p.getRed();
				int g = 255 - p.getGreen();
				int b = 255 - p.getBlue();
				
				// set the colors for the pixel
				p.setRGB(r, g, b);
			}
		}
	}

	/**
	* Method to mirror the left side of an image to the other side
	* @param image The 2D array of pixels
	*/
	public static void mirror(Pixel[][] image)
	{
		// traverse the left half of the array
		for (int row = 0; row < image.length; row++) {
			for (int col = 0; col < image[row].length / 2; col++) {
				
				// establish the right pixel that is equal distance from the middle as the left pixel
				Pixel leftPixel = image[row][col];
				Pixel rightPixel = image[row][image[row].length - 1 - col];

				// set the color for the right pixel to the left pixel's colors
				rightPixel.setRGB(leftPixel.getRed(), leftPixel.getGreen(), leftPixel.getBlue());
			}
		}
	}

	/**
	* Method to detect the edge of objects and things in images and make the colors of pixels either black or white
	* @param image The 2D array of pixels
	* @return the array containing the new image
	*/
	public static Pixel[][] edgeDetection(Pixel[][] image)
	{
		// set the default values, like the threshold, rows, and columns	
		int threshold = 30;
		int rows = image.length;
		int cols = image[0].length;

		// make a new array w/ the same size that will contain the new picture
		Pixel[][] newImage = new Pixel[rows][cols];

		// traverse the array 
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				// set the current looped throguh pixel
				Pixel p = image[r][c];
				// set the current difference to be found
				double leftDifference = 0;
				double topDifference = 0;

				// if the pixel is not at the very left edge, find the color distance
				if (c > 0) {
					leftDifference = colorDistance(p, image[r][c-1]);
				}
				// if the pixel is not at the very top, find the color distance
				if (r > 0) {
					topDifference = colorDistance(p, image[r-1][c]);
				}
				// if the difference is greater than 30
				if (leftDifference > threshold || topDifference > threshold) {
					// make a black pixel
					newImage[r][c] = new Pixel(0, 0, 0);
				// if it's less than less than 30
				} else {
					// make a white pixel
					newImage[r][c] = new Pixel(255, 255, 255);
				}
			}
		}
		// return the new image
		return newImage;
	}

	/**
	* Helper function for edgeDetection() that helps find the color distance between two pixels
	* @param p1 first pixel being used for comparision
	* @param p2 second pixel being used for comparision
	* @return a double containing the amount of color distance
	*/
	public static double colorDistance(Pixel p1, Pixel p2)
	{
		// find the difference between each pixel's different colors
		int redDifference = p1.getRed() - p2.getRed();
		int greenDifference = p1.getGreen() - p2.getGreen();
		int blueDifference = p1.getBlue() - p2.getBlue();

		// return the color distance
		return Math.sqrt(redDifference * redDifference + greenDifference * greenDifference + blueDifference * blueDifference);
	}

	/**
	* Method to blur an image
	* @param image The 2D array of pixels
	* @param size affects the amount of blurring
	* @return the array containing the new blurred image
	*/
	public static Pixel[][] blur(Pixel[][] image, int size)
	{
		// establish the height and width (should be the same for new photo/array too)
		int height = image.length;
	    int width = image[0].length;

	    // create a new array that will have the new blurred image
		Pixel[][] blurred =  new Pixel[height][width];
		
		// create an int offset which helps with looking at the block for each pixel (p)
		// this is because p - offset to p + offset is the range of the block you want to look for
		// so in total the length/width is equivalent to the original size integer
		int offset = size / 2;

		// loop through the original image
		for (int r = 0; r < height; r++) {
			for (int c = 0; c < width; c++) {

				//set up total values useful for averaging colors later
				int redTotal = 0;
				int greenTotal = 0;
				int blueTotal = 0;
				int count = 0;

				// now for the current row and column pixel, look at the block around it
				for (int row = -offset; row <= offset; row++) {
					for (int col = -offset; col <= offset; col++) {
						
						// the current pixel row + column values in the block that needs to be added into the average
						int currentRowValue = r + row;
						int currentColValue = c + col;

						// check to make sure that this pixel's block doesn't go outside the photo
						if (currentRowValue >= 0 && currentRowValue < height && currentColValue >= 0 && currentColValue < width) {
							
							// create the pixel + add the colors to the average
							Pixel p = image[currentRowValue][currentColValue];
							redTotal += p.getRed();
							greenTotal += p.getGreen();
							blueTotal += p.getBlue();
							count++;
						}
					}
				}

				// average the colors in the block
				blurred[r][c] = new Pixel(redTotal / count, greenTotal / count, blueTotal / count);
			}
		}

		// return the new blurred image
		return blurred;
	}

	/**
	* Method to crop an image
	* @param image The 2D array of pixels
	* @param startRow starting row to start the new image
	* @param startColumn starting column to start the new image
	* @param height the height of the new image
	* @param width the width of the new image
	* @return the new image array containing the cropped image
	*/
	public static Pixel[][] crop(Pixel[][] image, int startRow, int startColumn, int height, int width)
	{
		// make an empty array that will contain the cropped image
		Pixel[][] cropped = new Pixel[height][width];

		// traverse the array
		for (int row = 0; row < height; row++) {
			for (int col = 0; col < width; col++) {

				int currentRow = startRow + row;
				int currentCol = startColumn + col;

				// if it's not out of bounds
				if (currentRow >= 0 && currentRow < image.length && currentCol >= 0 && currentCol < image[0].length) {

					// make it the necesary colored pixel
					Pixel p = image[currentRow][currentCol];
					cropped[row][col] = new Pixel(p.getRed(), p.getGreen(), p.getBlue()); 

				// if it's out of bounds
				} else {

					// make the pixel black
					cropped[row][col] = new Pixel(0, 0, 0);

				}
			}
		}

		// return the cropped image
		return cropped;
	}

	/**
	* Method to make an image into pop art (a photo with 4 of the same photo)
	* Each corner gray, red, green or blue
	* @param image The 2D array of pixels
	* @return the new array containing the pop art
	*/
	public static Pixel[][] popArt(Pixel[][] image)
	{
		// establish the height and width
		int height = image.length;
	    int width = image[0].length;

		// make the new the image have 4 of the image, 
		Pixel[][] newImage = new Pixel[image.length * 2][image[0].length * 2];

		for (int r = 0; r < height; r++) {
			for (int c = 0; c < width; c++) {
				// get the current pixel from the original image
				Pixel p = image[r][c];

				// get the colors from the pixel
				int red = p.getRed();
				int green = p.getGreen();
				int blue = p.getBlue();

				// Top left: grayscale
				// find the average color value
				int gray = (red + green + blue) / 3;
				newImage[r][c] = new Pixel(gray, gray, gray);

				// Top right: red
				newImage[r][c + width] = new Pixel(red, 0, 0);

				// Bottom left: green
				newImage[r + height][c] = new Pixel(0, green, 0);

				// Bottom-right: blue
				newImage[r + height][c + width] = new Pixel(0, 0, blue);
			}
		}

		// return the new image
		return newImage;

	}

	/**
	* Method to compress an image to only a few possible values for R, G, and B
	* @param image The 2D array of pixels
	*/
	public static void compress(Pixel[][] image)
	{
    	// traverse the compress image
		for (int row = 0; row < image.length; row++) {
			for (int col = 0; col < image[row].length; col++) {
				
				// set p to the current pixel being looped through
				Pixel p = image[row][col];

				// put each color into the certain bucket it needs to be in (based on r / 64, 4 options)
				// then, make 4 possible values (0, 85, 170, 255)
				int r = (p.getRed() / 64) * 64;
				int g = (p.getGreen() / 64) * 64;
				int b = (p.getBlue() / 64) * 64;

				// set the new values to the pixel
				p.setRGB(r, g, b);
			}
		}
	}				
	
	/**
	* Method to read an image from a png file and store into a 2D array of pixels
	* @param filename The file that contains the image
	* @return 2D array of pixels
	*/
	public static Pixel[][] readImage(String filename)
	{
		// Read the image as a buffered image
		BufferedImage img = null;
		try
		{
			File infile = new File(filename);
			img = ImageIO.read(infile);
		}
		catch(IOException e)
		{
			System.out.println("Cannot read file " + filename);
			System.exit(1);
		}
		// Create a 2D array of pixels with the same size as the buffered image
		int width = img.getWidth();
		int height = img.getHeight();
		Pixel[][] image = new Pixel[height][width];
		for(int i = 0; i < height; i++) {
			for(int j = 0; j < width; j++) {
				int[] RGB = Pixel.ValueToRGB(img.getRGB(j, i));
				image[i][j] = new Pixel(RGB[0], RGB[1], RGB[2]);
			}
		}
		
		// Return the 2D array of pixels
		return image;
	}
	
	/**
	* Method to write an image stored in a 2D array of pixels to a jpg file
	* @param image The 2D array of pixels
	* @param filename The file that contains the image
	*/
	public static void writeImage(Pixel[][] image, String filename)
	{
		// Create a buffered image of the same size as the 2D array of pixels
		int height = image.length;
		int width = image[0].length;
		
		BufferedImage img = new BufferedImage(width, height,
		BufferedImage.TYPE_INT_RGB);
		
		// Scan all the pixels in the image and set the color value
		for(int i = 0; i < height; i++) {
			for(int j = 0; j < width ; j++) {
				int red = image[i][j].getRed();
				int green = image[i][j].getGreen();
				int blue = image[i][j].getBlue();
				int value = Pixel.RGBToValue(red, green, blue);
				img.setRGB(j, i, value);
			}
		}
		
		// Write the buffered image
		try
		{
				File outfile = new File(filename);
				ImageIO.write(img, "png", outfile);
		}
		catch(IOException e)
		{
			System.out.println("Cannot write file " + filename);
			System.exit(1);
		}
	}
}