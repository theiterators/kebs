package pl.iterators.kebs.core.macros.internal

import scala.collection.mutable

// the strongly connected components of a graph (Tarjan's algorithm): nodes with the same number are in one cycle
private[kebs] object Cycles {
  def apply(edges: Map[String, List[String]]): Map[String, Int] = {
    val index     = mutable.Map.empty[String, Int]
    val lowLink   = mutable.Map.empty[String, Int]
    val onStack   = mutable.Set.empty[String]
    val stack     = mutable.Stack.empty[String]
    val component = mutable.Map.empty[String, Int]
    var next      = 0
    var cycles    = 0

    def connect(node: String): Unit = {
      index(node) = next
      lowLink(node) = next
      next += 1
      stack.push(node)
      onStack += node
      edges.getOrElse(node, Nil).foreach { target =>
        if (!index.contains(target)) {
          connect(target)
          lowLink(node) = lowLink(node).min(lowLink(target))
        } else if (onStack(target)) lowLink(node) = lowLink(node).min(index(target))
      }
      if (lowLink(node) == index(node)) {
        var member = ""
        while (member != node) {
          member = stack.pop()
          onStack -= member
          component(member) = cycles
        }
        cycles += 1
      }
    }

    (edges.keySet ++ edges.values.flatten).foreach(node => if (!index.contains(node)) connect(node))
    component.toMap
  }
}
