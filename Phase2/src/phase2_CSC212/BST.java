package phase2_CSC212;

public class BST<K extends Comparable<K>, T> implements IBST<K, T> {
	private BSTNode<K, T> root, current;
	private int count;

	public BST() {
		root = current = null;
		count = 0;
	}

	public boolean empty() {
		return root == null;
	}

	public int size() {
		return count;
	}

	public T retrieve() {
		return current.data;
	}
	
	public boolean findKey(K tkey) {
		BSTNode<K, T> p = root, q = root;

		if (empty())
			return false;

		while (p != null) {
			q = p;
			int res = tkey.compareTo(p.key);
			if (res == 0) {
				current = p;
				return true;
			}
			else if (res < 0)
				p = p.left;
			else
				p = p.right;
		}

		current = q;
		return false;
	}
	
	public boolean insert(K k, T val) {
		BSTNode<K, T> p, q = current;

		if (findKey(k)) {
			current = q;
			return false;
		}

		p = new BSTNode<K, T>(k, val);
		if (empty())
			root = p;
		else if (k.compareTo(current.key) < 0)
			current.left = p;
		else
			current.right = p;

		current = p;
		count++;
		return true;
	}
	
	public LinkedList<T> inOrder() {
		LinkedList<T> list = new LinkedList<T>();
		inOrder(root, list);
		return list;
	}

	private void inOrder(BSTNode<K, T> p, LinkedList<T> list) {
		if (p == null)
			return;

		inOrder(p.left, list);
		list.insert(p.data);
		inOrder(p.right, list);
	}
	
	public boolean removeKey(K k) {
		BSTNode<K, T> p = root;
		BSTNode<K, T> q = null;
		boolean found = false;

		while ((p != null) && (!found)) {
			int res = k.compareTo(p.key);
			if (res < 0) {
				q = p;
				p = p.left;
			} else if (res > 0) {
				q = p;
				p = p.right;
			} else
				found = true;
		}

		if (!found)
			return false;

		if ((p.left != null) && (p.right != null)) {
			BSTNode<K, T> min = p.right;
			q = p;
			while (min.left != null) {
				q = min;
				min = min.left;
			}
			p.key = min.key;
			p.data = min.data;
			deleteNode(min, q);
		}
		else
			deleteNode(p, q);

		count--;
		current = root;
		return true;
	}

	private void deleteNode(BSTNode<K, T> n, BSTNode<K, T> parent) {
		BSTNode<K, T> child;
		if (n.left != null)
			child = n.left;
		else
			child = n.right;

		if (parent == null)
			root = child;
		else if (parent.left == n)
			parent.left = child;
		else
			parent.right = child;
	}
	
	public int height() {
		return height(root);
	}

	private int height(BSTNode<K, T> p) {
		if (p == null)
			return 0;

		int leftH = height(p.left);
		int rightH = height(p.right);
		return 1 + Math.max(leftH, rightH);
	}
	
	public int nbKeyComp(K key) {
		BSTNode<K, T> p = root;
		int comps = 0;

		while (p != null) {
			comps++;
			int res = key.compareTo(p.key);
			if (res == 0)
				return comps;
			else if (res < 0)
				p = p.left;
			else
				p = p.right;
		}
		return comps;
	}
	
	public LinkedList<T> rangeSearch(K low, K high) {
		LinkedList<T> list = new LinkedList<T>();
		rangeSearch(root, low, high, list);
		return list;
	}

	private void rangeSearch(BSTNode<K, T> p, K low, K high, LinkedList<T> list) {
		if (p == null)
			return;

		int cmpLow = p.key.compareTo(low);
		int cmpHigh = p.key.compareTo(high);

		if (cmpLow > 0)
			rangeSearch(p.left, low, high, list);
		if (cmpLow >= 0 && cmpHigh <= 0)
			list.insert(p.data);
		if (cmpHigh < 0)
			rangeSearch(p.right, low, high, list);
	}
}