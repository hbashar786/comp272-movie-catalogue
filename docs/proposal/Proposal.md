# COMP 272/400C — Term Project Proposal

## Application B: Movie Catalogue Search Backend

**Team:** Brendan Gallagher · Hamza Bashar
**Repository:** https://github.com/hbashar786/comp272-movie-catalogue

| Member | Main responsibilities (Tentative) |
|---|---|
| Hamza Bashar | DatasetReader, Solution 1 (HashMap + sorted ArrayList), its tests and counters |
| Brendan Gallagher | Solution 2 (HashMap + TreeMap), benchmark harness, plots |
| Both | Requirements, hypotheses, shared tests, report, presentation |

We would like to do is Application B, the movie catalogue search backend. We selected the MovieLens Latest Small dataset for development and the full MovieLens 32M dataset for the experiments, both provided by GroupLens at the University of Minnesota. To verify that the dataset could be used in our application, we implemented the DatasetReader class in Java. Our program successfully loaded 9,742 movies and 100,836 ratings from the CSV files of the small dataset, and 87,585 movies and 32,000,204 ratings from those of the 32M dataset. We verified that movie IDs, titles, release years, genres, and ratings were extracted correctly by examining sample records. This confirms that the dataset is compatible with our application and can be used for development and testing.

Lines are skipped only if malformed; titles without a year are kept with year 0, so they can still be found by ID but never appear in a year-range query.

| Parsed Data | ml-latest-small | ml-32m |
|---|---|---|
| **movies.csv** | | |
| Movies loaded (largest ID) | 9,742 (193,609) | 87,585 (292,757) |
| Lines skipped (malformed) | 0 | 0 |
| Titles without a year (kept, year 0) | 13 | 617 |
| Years covered (distinct) · busiest year | 1902–2018 (106) · 2002: 311 | 1874–2023 (142) · 2017: 3,269 |
| Movies in 2015 / 2010–2019 / 1970–2019 | 274 / 1,931 / 8,669 | 3,080 / 27,972 / 64,028 |
| **ratings.csv** | | |
| Ratings loaded | 100,836 | 32,000,204 |
| Lines skipped (malformed) | 0 | 0 |
| Ratings of movies not in movies.csv | 0 | 0 |
| Movies with ≥ 1 rating | 9,724 | 84,432 |
| Movies with ≥ 50 ratings (of which 2010–2019) | 450 (18) | 16,034 (4,123) |
| Most ratings for one movie | 329 | 102,929 |
| Time to read movies.csv · ratings.csv | 25 ms · 28 ms | 83 ms · 2.8 s |

## Functional Requirements

Our application will be a movie catalogue search system that stores movie information and user ratings. The system will use the MovieLens dataset and support the following operations:

1. **Insert Movie (`insertMovie`):** Add a movie to the catalogue. If a movie with the same ID already exists, its information will be updated while preserving its ratings.
2. **Search by ID (`getById`):** Find a movie using its unique ID. If the movie does not exist, the system will return null.
3. **Add Rating (`addRating`):** Record a rating between 0.5 and 5.0 for an existing movie. If the movie does not exist, the rating will be ignored. The method returns true if the rating was recorded and false otherwise.
4. **Rating Count (`ratingCount`):** Return the number of ratings associated with a movie, or zero if the movie has no ratings or does not exist.
5. **Average Rating (`averageRating`):** Calculate the average rating for a movie, returning 0.0 if no ratings exist. It also returns 0.0 if the movie does not exist.
6. **Search by Year Range (`moviesInYears`):** Return movies released within a specified range of years, sorted by release year and then movie ID. An invalid range will return an empty list. Both ends of the range are inclusive; a range is invalid when from > to. The result is never null.
7. **Top-Rated Movies (`topRated`):** Find the top k highest-rated movies within a specified year range, considering only movies that meet the minimum rating count and have at least one rating. Results will be sorted by average rating in descending order, with ties broken by movie ID in ascending order. If k is zero or negative, the result will be empty. If fewer than k movies qualify, all qualifying movies will be returned.
8. **Size (`size`):** Return the number of movies in the catalogue.

These requirements will be implemented in both solutions using the same MovieCatalogue interface so their functionality and performance can be compared fairly.

## Non-Functional Requirements

Our movie catalogue application will aim to meet the six performance requirements provided in the Application B assignment sheet. These requirements will be evaluated using the full MovieLens 32M dataset with a maximum Java heap size of 4 GB.

| ID | Requirement | Target | Rationale |
|---|---|---|---|
| B‑N1 | Average movie lookup time | ≤ 1 microsecond | Every page view needs it, possibly several times (related movies). |
| B‑N2 | Average search time for a 10-year range | ≤ 10 milliseconds | Interactive browsing page; must feel instantaneous. |
| B‑N3 | Average time to retrieve the top 10 movies in a 10-year range, with at least 50 ratings each | ≤ 50 milliseconds | Interactive "best of the decade" page. |
| B‑N4 | Rating insertion throughput | ≥ 1,000,000 ratings per second | Replaying all 32 million ratings at start-up must take under a minute. Measured on ratings already in memory, because CSV parsing costs the same for both solutions. |
| B‑N5 | Time to load all movies | ≤ 1 second | Restart time after a crash. |
| B‑N6 | Memory used by the index, excluding title and genre strings | ≤ 150 bytes per movie | Leaves room for other indexes on the same server. |
| B‑N7 | Average `insertMovie` into the full catalogue | ≤ 5 microseconds | New movies arrive continually while the site is live, so one insert must not cost much more than a few lookups. |

These targets are intended to ensure the application can retrieve movie information quickly, support interactive searches, process large amounts of ratings, and use memory efficiently. We will compare our two data structure implementations against these requirements to determine which design is more suitable for the application.

## Data Structure Selection and Design

For our project, we plan to compare two implementations of the movie catalogue: a HashMap combined with a sorted ArrayList, and a HashMap combined with a Red-Black tree.

Both solutions will store each movie in a MovieData object that holds the movie along with its rating count and rating sum. The HashMap maps each ID to its MovieData, and the year index points to the same object, so adding a rating only updates one place. The year index uses the pair (year, ID) as its key, which lets many movies share a year and keeps them in the order the year-range search needs. If a movie is inserted again with a different year, its old entry is removed from the year index before the new one is added. For the top-rated search, we will go through the movies in the year range, skip those with too few ratings, and keep the k best in a java.util.PriorityQueue used as a min-heap of size k.

```
Solution 1: HashMap (ID → movie)   Sorted ArrayList by (year, ID): [ (1995,1) (1995,11) ... (2023,...) ]

Solution 2: HashMap (ID → movie)   Red-Black tree by (year, ID):        (2005,...)
                                                                        /        \
                                                                  (1995,11)   (2015,...)
```

Both designs will use the same HashMap by ID; only the year index will be different.

### Solution 1: HashMap and Sorted ArrayList

Our first solution will use a Java HashMap to store movies by their unique IDs. This will allow movies to be retrieved quickly, with an expected average lookup time of O(1). We will also use an ArrayList sorted by release year and movie ID to support searches within a range of years. Binary search can locate the beginning of the requested year range, and the matching movies can then be collected in order.

A disadvantage of this solution is that inserting a new movie into the sorted ArrayList may require shifting elements, resulting in O(n) insertion time. We will maintain a rating sum and count for each movie, allowing average ratings to be calculated without storing every individual rating.

movies.csv is sorted by ID, not by year, so inserting the movies one at a time would put each one at a random position in the list: O(n²) in total. To load the dataset, the list is therefore filled by appending every movie and sorting once, O(n log n). Single inserts after loading use binary search plus a shift.

### Solution 2: HashMap and Red-Black Tree

Our second solution will also use a HashMap for fast movie lookups by ID. However, instead of a sorted ArrayList, we will use Java's TreeMap, which is implemented using a Red-Black tree. The tree will organize movies using their release years and unique IDs as keys, allowing multiple movies to share the same year. This design will maintain sorted order automatically and support insertion into the tree in O(log n) time. It will also allow efficient year-range searches without scanning the entire catalogue. As in the first solution, rating sums and counts will be maintained separately.

### Reason for Comparison

We chose these two designs because both provide fast movie lookups, but they handle ordered data differently. We expect the sorted ArrayList to perform well for searching and bulk loading, while the Red-Black tree may perform better when movies are inserted or updated frequently. Comparing them will help determine which design better satisfies the application's performance requirements.

We plan to use the Java Collections Framework (HashMap, ArrayList, and TreeMap) for both implementations and document their behavior and performance characteristics in our final report.

The team writes the adapter classes, the binary search and shifting around the ArrayList, the composite key and topRated, and puts the instrumentation counters there; library internals (HashMap, TreeMap) cannot be instrumented.

Expected complexity of each operation (n = movies, r = movies in the year range, m = those with enough ratings):

| Operation | Solution 1: HashMap + sorted ArrayList | Solution 2: HashMap + TreeMap |
|---|---|---|
| getById, addRating, ratingCount, averageRating | O(1) average, O(log n) worst | O(1) average, O(log n) worst |
| insertMovie, new ID | O(log n) search + O(n) shift | O(log n) |
| insertMovie, year changed | O(n) remove + O(n) insert | O(log n) |
| Bulk load of n movies | O(n log n) (append, sort once) | O(n log n) |
| moviesInYears | O(log n + r) | O(log n + r) |
| topRated | O(log n + r + m log k) | O(log n + r + m log k) |
| size | O(1) | O(1) |
| Memory per movie (excluding strings), estimate | ≈ 124 bytes | ≈ 182 bytes |

## Expected Performance and Hypotheses

We expect both solutions to perform similarly when searching for movies by their unique IDs because both use a HashMap, which provides O(1) average lookup time. However, we expect differences in insertion performance and memory usage because the two solutions organize movies by release year differently.

### Hypothesis 1: Movie Lookup Performance

We predict that both solutions will have similar average lookup times when searching for movies by ID. Since both use a HashMap, their average lookup complexity should be O(1), regardless of the number of movies stored.

### Hypothesis 2: Movie Insertion Performance

We predict that Solution 2, using a Red-Black tree, will perform better when inserting individual movies into an existing catalogue. The tree can insert a movie in O(log n) time, while Solution 1 may need to shift elements in its sorted ArrayList, resulting in O(n) insertion time.

### Hypothesis 3: Year-Range Search Performance

We predict that Solution 1, using a sorted ArrayList, may perform faster during year-range searches even though both solutions have an expected complexity of O(log n + r). This is because an ArrayList stores references in contiguous memory, which can make traversing matching movies more efficient than navigating tree nodes.

### Hypothesis 4: Memory Usage

We predict that Solution 1 will use less memory for its year index than Solution 2. An ArrayList stores references in an underlying array, while a Red-Black tree requires additional node references and balancing information. We will test this by measuring the memory footprint of both implementations.

### Hypothesis 5: Bulk Loading Performance

We predict that Solution 1 will load all the movies faster than Solution 2 if its ArrayList is filled first and then sorted once, instead of being kept sorted after every insertion. Because the movies file is sorted by movie ID and not by release year, inserting the movies one at a time into the sorted ArrayList would require shifting elements for almost every movie, resulting in O(n²) total time, while sorting once takes O(n log n) time. The Red-Black tree must create and balance a separate node for every movie, which should make it slower than building a single array. We will test this by measuring the time to load all movies with both solutions.

### Hypothesis 6: Rating and Top-Rated Query Performance

We predict that both solutions will add ratings at a similar speed, since in both solutions a rating is recorded by finding the movie in the HashMap and updating its rating sum and count. We also predict that the time of a top-rated query will depend mostly on the number of movies in the requested year range and not on k, because only the k best movies need to be kept while the range is traversed. We will test this by measuring the rating throughput and the top-rated query time for year ranges of different sizes.