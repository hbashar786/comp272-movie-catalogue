package movies;
import java.io.*;
import java.util.*;
import java.nio.file.*;

public class Demo {

    static MovieCatalogue[] catalogues = {new Solution1(), new Solution2()};
    static String[] names = {"Solution 1 (HashMap + sorted ArrayList)", "Solution 2 (HashMap + TreeMap)"};

    public static void main(String[] args) throws IOException
    {
        Path data = Path.of(args.length > 0 ? args[0] : "data/ml-32m");
        Scanner input = new Scanner(System.in);
        System.out.println("Loading " + data + " into both solutions...");
        List<Movie> movies = DatasetReader.readMovies(data.resolve("movies.csv"));
        for (int s = 0; s < 2; s++)
        {
            long start = System.nanoTime();
            for (Movie m : movies)
            {
                catalogues[s].insertMovie(m);
            }
            long middle = System.nanoTime();
            long ratings = DatasetReader.replayRatings(data.resolve("ratings.csv"), catalogues[s]);
            long end = System.nanoTime();
            System.out.printf("%s: %,d movies in %.0f ms, %,d ratings in %.1f s%n", names[s], catalogues[s].size(), (middle - start) / 1e6, ratings, (end - middle) / 1e9);
        }
        int choice = -1;
        while (choice != 0)
        {
            System.out.println();
            System.out.println("1 getById   2 moviesInYears   3 topRated   4 addRating   5 insertMovie   0 quit");
            System.out.print("Choice: ");
            choice = input.nextInt();
            if(choice == 1)
            {
                System.out.print("Movie ID: ");
                int id = input.nextInt();
                for (int s = 0; s < 2; s++)
                {
                    long start = System.nanoTime();
                    Movie m = catalogues[s].getById(id);
                    long time = System.nanoTime() - start;
                    System.out.printf("%s (%.1f us)%n", names[s], time / 1e3);
                    if(m == null)
                    {
                        System.out.println("   No movie with this ID.");
                    }
                    else
                    {
                        System.out.printf("   %s (%d) %s, %d ratings, average %.2f%n", m.title(), m.year(), m.genres(), catalogues[s].ratingCount(id), catalogues[s].averageRating(id));
                    }
                }
            }
            else if(choice == 2)
            {
                System.out.print("From year: ");
                int from = input.nextInt();
                System.out.print("To year: ");
                int to = input.nextInt();
                for (int s = 0; s < 2; s++)
                {
                    long start = System.nanoTime();
                    List<Movie> result = catalogues[s].moviesInYears(from, to);
                    long time = System.nanoTime() - start;
                    System.out.printf("%s: %,d movies (%.1f us)%n", names[s], result.size(), time / 1e3);
                    for (int i = 0; i < result.size() && i < 5; i++)
                    {
                        System.out.printf("   %d  %s (%d)%n", result.get(i).id(), result.get(i).title(), result.get(i).year());
                    }
                }
            }
            else if(choice == 3)
            {
                System.out.print("From year: ");
                int from = input.nextInt();
                System.out.print("To year: ");
                int to = input.nextInt();
                System.out.print("k: ");
                int k = input.nextInt();
                System.out.print("Minimum number of ratings: ");
                int min = input.nextInt();
                for (int s = 0; s < 2; s++)
                {
                    long start = System.nanoTime();
                    List<Movie> result = catalogues[s].topRated(from, to, k, min);
                    long time = System.nanoTime() - start;
                    System.out.printf("%s (%.1f us)%n", names[s], time / 1e3);
                    for (int i = 0; i < result.size(); i++)
                    {
                        Movie m = result.get(i);
                        System.out.printf("   %2d. %.3f  %s (%d), %,d ratings%n", i + 1, catalogues[s].averageRating(m.id()), m.title(), m.year(), catalogues[s].ratingCount(m.id()));
                    }
                }
            }
            else if(choice == 4)
            {
                System.out.print("Movie ID: ");
                int id = input.nextInt();
                System.out.print("Rating (0.5 to 5.0): ");
                double rating = input.nextDouble();
                for (int s = 0; s < 2; s++)
                {
                    boolean added = catalogues[s].addRating(id, rating);
                    System.out.printf("%s: %s, now %d ratings, average %.3f%n", names[s], added ? "added" : "no such movie", catalogues[s].ratingCount(id), catalogues[s].averageRating(id));
                }
            }
            else if(choice == 5)
            {
                System.out.print("Movie ID: ");
                int id = input.nextInt();
                System.out.print("Year: ");
                int year = input.nextInt();
                input.nextLine();
                System.out.print("Title: ");
                String title = input.nextLine();
                for (int s = 0; s < 2; s++)
                {
                    long start = System.nanoTime();
                    catalogues[s].insertMovie(new Movie(id, title, year, List.of()));
                    long time = System.nanoTime() - start;
                    System.out.printf("%s: inserted in %.1f us, %,d movies%n", names[s], time / 1e3, catalogues[s].size());
                }
            }
        }
        input.close();
    }
}