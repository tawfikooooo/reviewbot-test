package fr.uge.unorderedvec;

import java.util.AbstractCollection;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;

public final class UnorderedVec<E> extends AbstractCollection<E> implements Iterable<E>{
	private E[] array; 
	private int size; 
	
	public UnorderedVec() {
		@SuppressWarnings("unchecked")
		E[] array = (E[]) new Object[16];
		this.array = array; 
		super(); 
	}
	
	@Override
	public boolean add(E element) {
	  Objects.requireNonNull(element);
	  if (size == array.length) {
	    grow();
	  }
	  array[size++] = element;
	  return true; 
	}

	private void grow() {
	  if (array.length == Integer.MAX_VALUE - 8) {
	    throw new OutOfMemoryError("vec too big");
	  }
	  var newLength = (int) Math.min(2L * array.length, Integer.MAX_VALUE - 8);
	  array = Arrays.copyOf(array, newLength);
	}
	
	public int size() {
		return this.size; 
	}
	
	@Override
	public Iterator<E> iterator() {
	  return new Iterator<>() {
	    private int index;
	    private boolean canRemove;   // remove() autorisé ?

	    @Override
	    public boolean hasNext() {
	      return index < size;
	    }

	    @Override
	    public E next() {
	      if (!hasNext()) {
	        throw new NoSuchElementException();
	      }
	      canRemove = true;          // on vient de renvoyer un élément : remove() devient possible
	      return array[index++];
	    }

	    @Override
	    public void remove() {
	      if (!canRemove) {
	        throw new IllegalStateException();
	      }
	      canRemove = false;         // pas deux remove() de suite
	      index--;                   // la case de l'élément renvoyé par next()
	      size--;
	      array[index] = array[size];   // le dernier bouche le trou
	      array[size] = null;           // pour le garbage collector
	    }
	  };
	}
	
	private int indexOf(Object o) {
	  for (var i = 0; i < size; i++) {
	    if (array[i].equals(o)) {
	      return i;
	    }
	  }
	  return -1;
	}

	public boolean remove(Object o) {
	  Objects.requireNonNull(o);
	  var index = indexOf(o);
	  if (index == -1) {
	    return false;
	  }
	  size--;
	  array[index] = array[size];   
	  array[size] = null;        
	  return true;
	}
	
	@Override
	public String toString() {
		var stringJ = new StringJoiner(", ", "<", ">"); 
		for (int i = 0; i < size; i++) {
			stringJ.add(array[i].toString()); 
		}
		return stringJ.toString(); 
	}
	
	private static Map<Object, Long> counts(UnorderedVec<?> vec) {
	  return Arrays.stream(vec.array, 0, vec.size)
	      .collect(Collectors.groupingBy(e -> e, Collectors.counting()));
	}

	@Override
	public boolean equals(Object o) {
	  return o instanceof UnorderedVec<?> other
	      && size == other.size
	      && counts(this).equals(counts(other));
	}
	
	@Override
	public int hashCode() {
	  var hash = 0;
	  for (var i = 0; i < size; i++) {
	    hash += array[i].hashCode();
	  }
	  return hash;
	}
}
