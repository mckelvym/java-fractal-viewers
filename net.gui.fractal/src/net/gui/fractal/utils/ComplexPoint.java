////////////////////////////////////////////////////////////////////////////////
// ComplexPoint Class //////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////
// Copyright 2000 - David Leberknight - Anyone may use this code for any reason
// at any time, provided that they give an appropriate reference to this source,
// and send David some email ( david@leberknight.com ).
//
// The ComplexPoint class holds an imaginary (complex) point.

package net.gui.fractal.utils;

public class ComplexPoint
{
  private Double m_Real;
  private Double m_Imaginary;

  public ComplexPoint(Double p_Real, Double p_Imaginary)
  {
    this.m_Real = p_Real;
    this.m_Imaginary = p_Imaginary;
  }

  public ComplexPoint()
  {
    m_Real = 0.0;
    m_Imaginary = 0.0;
  }

  public Double getImaginary()
  {
    return m_Imaginary;
  }

  public Double getReal()
  {
    return m_Real;
  }
  
  public void set(ComplexPoint p_ComplexPoint)
  {
    m_Real = p_ComplexPoint.getReal();
    m_Imaginary = p_ComplexPoint.getImaginary();
  }

  public void set(Double p_Real, Double p_Imaginary)
  {
    m_Real = p_Real;
    m_Imaginary = p_Imaginary;
  }
}