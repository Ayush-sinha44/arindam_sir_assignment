import java.io.*;
import java.util.*;

public class FlightDijkstra {

    static class Flight {
        int nbr;
        int dep;
        int arr;

        Flight(int nbr, int dep, int arr) {
            this.nbr = nbr;
            this.dep = dep;
            this.arr = arr;
        }
    }

    static class Pair implements Comparable<Pair> {
        int v;
        String psf;
        int time;

        Pair(int v, String psf, int time) {
            this.v = v;
            this.psf = psf;
            this.time = time;
        }

        public int compareTo(Pair other) {
            return this.time - other.time;
        }
    }

    static int toMinutes(int hhmm) {
        int h = hhmm / 100;
        int m = hhmm % 100;
        return h * 60 + m;
    }

    static String toHHMM(int mins) {
        mins = mins % (24 * 60);

        int h = mins / 60;
        int m = mins % 60;

        return String.format("%02d:%02d", h, m);
    }

    public static void main(String[] args) throws Exception {

        Scanner file = new Scanner(new File("flights.txt"));

        HashMap<String,Integer> airportId = new HashMap<>();
        HashMap<Integer,String> airportName = new HashMap<>();

        ArrayList<String[]> data = new ArrayList<>();

        int id = 0;

        while(file.hasNext()) {

            String src = file.next();
            String dep = file.next();
            String dest = file.next();
            String arr = file.next();

            data.add(new String[]{src, dep, dest, arr});

            if(!airportId.containsKey(src)) {
                airportId.put(src, id);
                airportName.put(id, src);
                id++;
            }

            if(!airportId.containsKey(dest)) {
                airportId.put(dest, id);
                airportName.put(id, dest);
                id++;
            }
        }

        file.close();

        int vtces = id;

        ArrayList<Flight>[] graph = new ArrayList[vtces];

        for(int i = 0; i < vtces; i++) {
            graph[i] = new ArrayList<>();
        }

        for(String[] row : data) {

            String src = row[0];
            int dep = Integer.parseInt(row[1]);

            String dest = row[2];
            int arr = Integer.parseInt(row[3]);

            int u = airportId.get(src);
            int v = airportId.get(dest);

            graph[u].add(
                new Flight(
                    v,
                    toMinutes(dep),
                    toMinutes(arr)
                )
            );
        }

        Scanner sc = new Scanner(System.in);

        System.out.print("Source Airport: ");
        String sourceAirport = sc.next();

        System.out.print("Start Time(HHMM): ");
        int startTime = sc.nextInt();

        int source = airportId.get(sourceAirport);

        PriorityQueue<Pair> pq = new PriorityQueue<>();

        boolean[] visited = new boolean[vtces];

        pq.add(
            new Pair(
                source,
                sourceAirport,
                toMinutes(startTime)
            )
        );

        while(!pq.isEmpty()) {

            Pair rem = pq.remove();

            if(visited[rem.v])
                continue;

            visited[rem.v] = true;

            System.out.println(
                airportName.get(rem.v)
                + " via "
                + rem.psf
                + " Arrival Time = "
                + toHHMM(rem.time)
            );

            for(Flight e : graph[rem.v]) {

                if(visited[e.nbr])
                    continue;

                int availableTime;

                if(rem.v == source)
                    availableTime = rem.time;
                else
                    availableTime = rem.time + 40;

                if(e.dep >= availableTime) {

                    pq.add(
                        new Pair(
                            e.nbr,
                            rem.psf + " -> " + airportName.get(e.nbr),
                            e.arr
                        )
                    );
                }
            }
        }

        sc.close();
    }
}
