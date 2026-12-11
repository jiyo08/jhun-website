package scholarmatch.util;

import scholarmatch.model.Applicant;
import scholarmatch.structures.*;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Optional empirical benchmark. Writes actual measured timings; never supplies fabricated values. */
public final class BenchmarkRunner {
    private static final int[] SIZES={100,1000,5000}; private static final int TRIALS=5;
    public static void main(String[] args) throws Exception {
        Path out=Path.of(args.length==0?"benchmark-results.csv":args[0]);
        try(PrintWriter w=new PrintWriter(Files.newBufferedWriter(out))){
            w.println("operation,dataset_size,trial,elapsed_ns");
            for(int n:SIZES)for(int trial=1;trial<=TRIALS;trial++){
                List<Applicant> data=generate(n,trial);w.printf("hash_lookup,%d,%d,%d%n",n,trial,hashLookup(data));
                w.printf("dynamic_array_append,%d,%d,%d%n",n,trial,arrayAppend(data));
                w.printf("circular_queue_enqueue_dequeue,%d,%d,%d%n",n,trial,queue(data));
                w.printf("bst_insert_and_traversal,%d,%d,%d%n",n,trial,bst(data));
                w.printf("binary_heap_insert_remove,%d,%d,%d%n",n,trial,heap(data));
            }
        }
        System.out.println("Benchmark results written to: "+out.toAbsolutePath());
        System.out.println("Trials per size: "+TRIALS+"; sizes: 100, 1000, 5000. Timings are machine-dependent.");
    }
    private static List<Applicant> generate(int n,int seed){List<Applicant> out=new ArrayList<>();Random r=new Random(seed);for(int i=0;i<n;i++)out.add(new Applicant("B"+i,"Benchmark "+i,"Test School","1st Year",r.nextDouble()*100,r.nextDouble()*500000));return out;}
    private static long hashLookup(List<Applicant> data){ApplicantHashTable h=new ApplicantHashTable();for(Applicant a:data)h.put(a.getApplicantId(),a);long t=System.nanoTime();for(Applicant a:data)h.get(a.getApplicantId());return System.nanoTime()-t;}
    private static long arrayAppend(List<Applicant> data){DynamicArray<Applicant> a=new DynamicArray<>();long t=System.nanoTime();for(Applicant x:data)a.add(x);return System.nanoTime()-t;}
    private static long queue(List<Applicant> data){CircularQueue<String> q=new CircularQueue<>();long t=System.nanoTime();for(Applicant a:data)q.enqueue(a.getApplicantId());while(!q.isEmpty())q.dequeue();return System.nanoTime()-t;}
    private static long bst(List<Applicant> data){GpaBinarySearchTree tree=new GpaBinarySearchTree();long t=System.nanoTime();for(Applicant a:data)tree.insert(a);tree.inOrder();return System.nanoTime()-t;}
    private static long heap(List<Applicant> data){PriorityQueue q=new PriorityQueue();long t=System.nanoTime();for(Applicant a:data)q.add(a);while(!q.isEmpty())q.remove();return System.nanoTime()-t;}
}
