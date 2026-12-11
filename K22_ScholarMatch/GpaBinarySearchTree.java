package scholarmatch.structures;

import scholarmatch.model.Applicant;
import java.util.ArrayList;
import java.util.List;

/** Recursive, unbalanced BST; equal ratings are inserted to the right. */
public final class GpaBinarySearchTree {
    private static final class Node { Applicant value; Node left,right; Node(Applicant a){value=a;} }
    private Node root; private int size;
    public void clear(){root=null;size=0;} public int size(){return size;}
    public void insert(Applicant a){root=insert(root,a);size++;}
    private Node insert(Node n,Applicant a){if(n==null)return new Node(a);if(a.getAcademicRating()<n.value.getAcademicRating())n.left=insert(n.left,a);else n.right=insert(n.right,a);return n;}
    public List<Applicant> inOrder(){List<Applicant> out=new ArrayList<>();traverse(root,out);return out;}
    private void traverse(Node n,List<Applicant> out){if(n==null)return;traverse(n.left,out);out.add(n.value);traverse(n.right,out);}
}
