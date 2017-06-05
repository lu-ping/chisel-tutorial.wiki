### Introduction -- A Chisel Router
This page will take you through a very detailed, nearly line by line walk through of the implementation of a Router and of the code that tests that implementation. Along the way there will be links to further discussions on specific topics, in particular, the relation ship between what is Chisel and what is Scala.

Our Router will support three operations:
- Rout: An input packet will be routed to a specific output based on the packet header.  The output is configurable.
- Write: Sets the routing table, i.e. maps the packet header to a specific output
- Read: Allows the routing table to be read.
This router has flow control, so operations will only be performed when input is valid and receiving outputs are ready. Let's get started.

### The source files.
If you have gotten this far you probably already have understand the organization of a Chisel project.  This write-up is about two files:
1. src/main/scala/examples/Router.scala
2. src/test/scala/examples/RouterTests.scala

#### The top
```scala
  1  // See LICENSE for license details.
  2
  3  package examples
  4
```
Line 1 ```//``` is a comment prefix, this comment is just advising users to read the accompanying license file.  
Line 3 specifies the package name the package name. Package names should reflect the directory hierarchy of the containing files.  See [Scala: Things you should know](https://github.com/ucb-bar/chisel3/wiki/Scala-Things-You-Should-Know/_edit#packages)
### Add more features
The router as it stands now does not check that its input are valid. It's possible   